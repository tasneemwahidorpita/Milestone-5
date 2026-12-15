package com.example.carcompare.data.repository

internal data class CarReferenceLink(val label: String, val url: String)

internal object CarReferenceLinks {
    val byCarId: Map<Int, List<CarReferenceLink>> = mapOf(
        1 to listOf(
            CarReferenceLink("Auction Sheet BD", "https://auctionsheet.com.bd"),
            CarReferenceLink("BE FORWARD", "https://www.beforward.jp"),
            CarReferenceLink("Biswas Imports", "https://biswasimports.com")
        ),
        2 to listOf(
            CarReferenceLink("Auction Sheet BD", "https://auctionsheet.com.bd"),
            CarReferenceLink("BE FORWARD", "https://www.beforward.jp"),
            CarReferenceLink("Biswas Imports", "https://biswasimports.com")
        ),
        3 to listOf(
            CarReferenceLink("CAR VX", "https://carvx.jp"),
            CarReferenceLink("Bikroy Cars", "https://bikroy.com/en/ads/bangladesh/cars")
        ),
        4 to listOf(
            CarReferenceLink("Auction Sheet BD", "https://auctionsheet.com.bd"),
            CarReferenceLink("Biswas Imports", "https://biswasimports.com"),
            CarReferenceLink("Car Selection BD", "https://carselectionbd.com")
        ),
        5 to listOf(
            CarReferenceLink("Auction Sheet BD", "https://auctionsheet.com.bd"),
            CarReferenceLink("Biswas Imports", "https://biswasimports.com"),
            CarReferenceLink("Car Selection BD", "https://carselectionbd.com")
        ),
        6 to listOf(
            CarReferenceLink("Auction Sheet BD", "https://auctionsheet.com.bd"),
            CarReferenceLink("BE FORWARD", "https://www.beforward.jp"),
            CarReferenceLink("Authentic Autos BD", "https://authenticautos.com.bd")
        ),
        7 to listOf(
            CarReferenceLink("Auction Sheet BD", "https://auctionsheet.com.bd"),
            CarReferenceLink("Biswas Imports", "https://biswasimports.com"),
            CarReferenceLink("Car Selection BD", "https://carselectionbd.com")
        ),
        8 to listOf(
            CarReferenceLink("Auction Sheet BD", "https://auctionsheet.com.bd"),
            CarReferenceLink("Authentic Autos BD", "https://authenticautos.com.bd"),
            CarReferenceLink("Biswas Imports", "https://biswasimports.com")
        ),
        9 to listOf(
            CarReferenceLink("Auction Sheet BD", "https://auctionsheet.com.bd"),
            CarReferenceLink("BE FORWARD", "https://www.beforward.jp")
        ),
        10 to listOf(
            CarReferenceLink("Auction Sheet BD", "https://auctionsheet.com.bd"),
            CarReferenceLink("BE FORWARD", "https://www.beforward.jp")
        ),
        11 to listOf(
            CarReferenceLink("Auction Sheet BD", "https://auctionsheet.com.bd"),
            CarReferenceLink("Biswas Imports", "https://biswasimports.com"),
            CarReferenceLink("Car Selection BD", "https://carselectionbd.com")
        ),
        12 to listOf(
            CarReferenceLink("Auction Sheet BD", "https://auctionsheet.com.bd"),
            CarReferenceLink("Car Selection BD", "https://carselectionbd.com"),
            CarReferenceLink("Biswas Imports", "https://biswasimports.com")
        ),
        13 to listOf(CarReferenceLink("Nissan Bangladesh", "https://nissanbd.com")),
        14 to listOf(CarReferenceLink("Nissan Bangladesh", "https://nissanbd.com")),
        15 to listOf(CarReferenceLink("Mitsubishi Bangladesh", "https://mitsubishi-bd.com")),
        16 to listOf(CarReferenceLink("Mitsubishi Bangladesh", "https://mitsubishi-bd.com")),
        17 to listOf(CarReferenceLink("Hyundai Bangladesh", "https://hyundai-bd.com")),
        18 to listOf(CarReferenceLink("Hyundai Bangladesh", "https://hyundai-bd.com")),
        19 to listOf(CarReferenceLink("MG Bangladesh", "https://mgmotor.com.bd")),
        20 to listOf(CarReferenceLink("MG Bangladesh", "https://mgmotor.com.bd")),
        21 to listOf(CarReferenceLink("BYD Bangladesh", "https://bydauto.com.bd")),
        22 to listOf(CarReferenceLink("Chery Bangladesh", "https://www.cherybd.com")),
        23 to listOf(CarReferenceLink("Mitsubishi Bangladesh", "https://mitsubishi-bd.com")),
        24 to listOf(CarReferenceLink("Kia Bangladesh", "https://kiabangladesh.com"))
    )
}
