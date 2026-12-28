package com.example.data

import kotlin.math.ceil

object CostCalculatorEngine {

    const val BASE_ONE_WAY_KM = 2162

    fun calculate(
        inputs: CalculatorInputs,
        tariffs: TariffConfig,
        originCities: List<OriginCity>
    ): CostBreakdown {
        val cars = inputs.carCount.coerceIn(1, 5)
        val persons = inputs.personCount.coerceIn(1, 10)
        val days = inputs.totalDays.coerceAtLeast(1)
        val makkahNights = inputs.makkahNights.coerceAtLeast(0)
        val madinahNights = inputs.madinahNights.coerceAtLeast(0)
        val usdTry = inputs.usdToTry.coerceAtLeast(0.01)
        val sarTry = inputs.sarToTry.coerceAtLeast(0.01)

        val originExtraKm = originCities.firstOrNull { it.id == inputs.originCityId }?.extraKmToBorder ?: 0
        val oneWayKm = BASE_ONE_WAY_KM + originExtraKm
        val roundTripKm = oneWayKm * 2

        val jordanMultiplier = if (inputs.jordanTaxPerPerson) persons else cars
        val jordanUnitLabel = if (inputs.jordanTaxPerPerson) "kişi" else "araç"

        // OUTBOUND
        val trExitTry = tariffs.trExitFeeTryPerPerson * persons
        val syEntryUsd = tariffs.syriaVehicleEntryUsdPerCar * cars
        val syVisaUsd = tariffs.syriaTransitVisaUsdPerPerson * persons
        val syExitUsd = tariffs.syriaVehicleExitUsdPerCar * cars
        val joInsUsd = tariffs.jordanInsuranceUsdPerCar * cars
        val joTaxUsd = tariffs.jordanEntryTaxUsdPerUnit * jordanMultiplier
        val saInsSar = tariffs.saudiInsuranceSarPerCar * cars
        val saVisaUsd = tariffs.saudiVisaUsdPerPerson * persons

        val outboundItems = listOf(
            CostLineItem(
                label = "Türkiye Yurt Dışı Çıkış Harcı ($persons kişi)",
                originalAmountText = "${formatInt(trExitTry)} TL",
                amountTry = trExitTry,
                group = "Gidiş"
            ),
            CostLineItem(
                label = "Suriye Araç Girişi ($cars araç)",
                originalAmountText = "${formatInt(syEntryUsd)} USD",
                amountTry = syEntryUsd * usdTry,
                group = "Gidiş"
            ),
            CostLineItem(
                label = "Suriye Transit Vize ($persons kişi)",
                originalAmountText = "${formatInt(syVisaUsd)} USD",
                amountTry = syVisaUsd * usdTry,
                group = "Gidiş"
            ),
            CostLineItem(
                label = "Suriye Araç Çıkışı ($cars araç)",
                originalAmountText = "${formatInt(syExitUsd)} USD",
                amountTry = syExitUsd * usdTry,
                group = "Gidiş"
            ),
            CostLineItem(
                label = "Ürdün Araç Sigortası 54 JOD ($cars araç)",
                originalAmountText = "${formatInt(joInsUsd)} USD",
                amountTry = joInsUsd * usdTry,
                group = "Gidiş"
            ),
            CostLineItem(
                label = "Ürdün Giriş Vergisi 20 JOD ($jordanMultiplier $jordanUnitLabel)",
                originalAmountText = "${formatInt(joTaxUsd)} USD",
                amountTry = joTaxUsd * usdTry,
                group = "Gidiş"
            ),
            CostLineItem(
                label = "Suudi 3 Aylık Araç Sigortası ($cars araç)",
                originalAmountText = "${formatInt(saInsSar)} SAR",
                amountTry = saInsSar * sarTry,
                group = "Gidiş"
            ),
            CostLineItem(
                label = "Suudi 90 Günlük Vize ($persons kişi)",
                originalAmountText = "${formatInt(saVisaUsd)} USD",
                amountTry = saVisaUsd * usdTry,
                group = "Gidiş"
            )
        )
        val outboundTry = outboundItems.sumOf { it.amountTry }

        // INBOUND
        val retJoTaxUsd = tariffs.returnJordanEntryTaxUsdPerUnit * jordanMultiplier
        val retSyEntryUsd = tariffs.returnSyriaVehicleEntryUsdPerCar * cars
        val retSyVisaUsd = tariffs.returnSyriaTransitVisaUsdPerPerson * persons
        val retSyExitUsd = tariffs.returnSyriaVehicleExitUsdPerCar * cars

        val inboundItems = listOf(
            CostLineItem(
                label = "Suudi Arabistan Çıkış",
                originalAmountText = "Ücretsiz",
                amountTry = 0.0,
                group = "Dönüş"
            ),
            CostLineItem(
                label = "Ürdün Giriş Vergisi 20 JOD ($jordanMultiplier $jordanUnitLabel)",
                originalAmountText = "${formatInt(retJoTaxUsd)} USD",
                amountTry = retJoTaxUsd * usdTry,
                group = "Dönüş"
            ),
            CostLineItem(
                label = "Suriye Araç Girişi / Sigorta ($cars araç)",
                originalAmountText = "${formatInt(retSyEntryUsd)} USD",
                amountTry = retSyEntryUsd * usdTry,
                group = "Dönüş"
            ),
            CostLineItem(
                label = "Suriye Transit Vize ($persons kişi)",
                originalAmountText = "${formatInt(retSyVisaUsd)} USD",
                amountTry = retSyVisaUsd * usdTry,
                group = "Dönüş"
            ),
            CostLineItem(
                label = "Suriye Araç Çıkışı ($cars araç)",
                originalAmountText = "${formatInt(retSyExitUsd)} USD",
                amountTry = retSyExitUsd * usdTry,
                group = "Dönüş"
            ),
            CostLineItem(
                label = "Türkiye Giriş",
                originalAmountText = "Ücretsiz",
                amountTry = 0.0,
                group = "Dönüş"
            )
        )
        val inboundTry = inboundItems.sumOf { it.amountTry }

        // ACCOMMODATION, FOOD & FUEL
        val roomCount = ceil(persons.toDouble() / tariffs.roomCapacity.coerceAtLeast(1)).toInt()
        val makkahHotelSar = roomCount * tariffs.makkahRoomSarPerNight * makkahNights
        val madinahHotelSar = roomCount * inputs.madinahRoomSarPerNight * madinahNights
        val foodSar = persons * tariffs.dailyFoodSarPerPerson * days

        val hotelTry = (makkahHotelSar + madinahHotelSar) * sarTry
        val foodTry = foodSar * sarTry

        val fuelTryPerCar = if (inputs.useCustomFuelCalc) {
            (roundTripKm / 100.0) * inputs.fuelConsumptionPer100Km.coerceAtLeast(1.0) * inputs.fuelPricePerLiterTry.coerceAtLeast(1.0)
        } else {
            inputs.fuelSliderTryPerCar
        }
        val fuelTry = fuelTryPerCar * cars

        val stayAndFuelItems = listOf(
            CostLineItem(
                label = "Mekke Otel ($roomCount oda × $makkahNights gece)",
                originalAmountText = "${formatInt(makkahHotelSar)} SAR",
                amountTry = makkahHotelSar * sarTry,
                group = "Konaklama"
            ),
            CostLineItem(
                label = "Medine Otel ($roomCount oda × $madinahNights gece)",
                originalAmountText = "${formatInt(madinahHotelSar)} SAR",
                amountTry = madinahHotelSar * sarTry,
                group = "Konaklama"
            ),
            CostLineItem(
                label = "Günlük Yemek ($persons kişi × $days gün × 40 SAR)",
                originalAmountText = "${formatInt(foodSar)} SAR",
                amountTry = foodTry,
                group = "Yemek"
            ),
            CostLineItem(
                label = if (inputs.useCustomFuelCalc) {
                    "Yakıt ($cars araç × $roundTripKm km özel hesap)"
                } else {
                    "Yakıt ($cars araç gidiş-dönüş)"
                },
                originalAmountText = "${formatInt(fuelTry)} TL",
                amountTry = fuelTry,
                group = "Yakıt"
            )
        )

        val borderTotalTry = outboundTry + inboundTry
        val totalTry = borderTotalTry + hotelTry + foodTry + fuelTry
        val totalUsd = totalTry / usdTry
        val totalSar = totalTry / sarTry

        val perPersonTry = totalTry / persons
        val perPersonUsd = perPersonTry / usdTry
        val perPersonSar = perPersonTry / sarTry

        val savingsMin = (tariffs.flightTourMinUsdPerPerson - perPersonUsd).coerceAtLeast(0.0)
        val savingsMax = (tariffs.flightTourMaxUsdPerPerson - perPersonUsd).coerceAtLeast(0.0)

        return CostBreakdown(
            outboundItems = outboundItems,
            inboundItems = inboundItems,
            stayAndFuelItems = stayAndFuelItems,
            outboundTry = outboundTry,
            inboundTry = inboundTry,
            hotelTry = hotelTry,
            foodTry = foodTry,
            fuelTry = fuelTry,
            borderTotalTry = borderTotalTry,
            totalTry = totalTry,
            totalUsd = totalUsd,
            totalSar = totalSar,
            perPersonTry = perPersonTry,
            perPersonUsd = perPersonUsd,
            perPersonSar = perPersonSar,
            roomCount = roomCount,
            oneWayKm = oneWayKm,
            roundTripKm = roundTripKm,
            flightTourMinUsdPerPerson = tariffs.flightTourMinUsdPerPerson,
            flightTourMaxUsdPerPerson = tariffs.flightTourMaxUsdPerPerson,
            savingsUsdMin = savingsMin,
            savingsUsdMax = savingsMax
        )
    }

    fun convertToTry(amount: Double, currency: CurrencyCode, usdToTry: Double, sarToTry: Double): Double =
        when (currency) {
            CurrencyCode.TRY -> amount
            CurrencyCode.USD -> amount * usdToTry
            CurrencyCode.SAR -> amount * sarToTry
        }

    private fun formatInt(value: Double): String = String.format("%,.0f", value)
        .replace(',', '.')
}
