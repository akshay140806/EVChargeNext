package com.evchargenext.app.data.repository

import com.evchargenext.app.data.model.*

object TamilNaduData {

    val cities = listOf("All", "Chennai", "Coimbatore", "Madurai", "Trichy", "Salem",
        "Tirunelveli", "Vellore", "Erode", "Thanjavur", "Dindigul")

    data class EvCar(
        val brand: String,
        val model: String,
        val emoji: String,
        val batteryKwh: Double,       // usable battery capacity
        val consumptionKwhPer100km: Double, // real-world consumption
        val maxChargerKw: Double      // max DC charging speed
    ) {
        val displayName get() = "$brand $model"
        val rangeKm get() = ((batteryKwh * 0.85) / (consumptionKwhPer100km / 100)).toInt()
    }

    val evCars = listOf(
        // ── Tata ──────────────────────────────────────────────────────────
        EvCar("Tata", "Nexon EV (Long Range)", "🚗", 40.5, 14.5, 50.0),
        EvCar("Tata", "Nexon EV (Standard)", "🚗", 30.2, 14.0, 25.0),
        EvCar("Tata", "Punch EV (Long Range)", "🚙", 35.0, 13.5, 50.0),
        EvCar("Tata", "Punch EV (Standard)", "🚙", 25.0, 13.0, 25.0),
        EvCar("Tata", "Tiago EV (Long Range)", "🚗", 24.0, 12.5, 15.0),
        EvCar("Tata", "Tiago EV (Standard)", "🚗", 19.2, 12.0, 15.0),
        EvCar("Tata", "Curvv EV", "🚗", 55.0, 15.5, 70.0),
        EvCar("Tata", "Harrier EV", "🚙", 75.0, 18.0, 100.0),
        // ── MG ────────────────────────────────────────────────────────────
        EvCar("MG", "ZS EV (2024)", "🚙", 50.3, 16.0, 76.0),
        EvCar("MG", "Comet EV", "🚗", 17.3, 11.0, 7.4),
        EvCar("MG", "Windsor EV", "🚙", 38.0, 14.5, 50.0),
        // ── Hyundai ───────────────────────────────────────────────────────
        EvCar("Hyundai", "Ioniq 5 (Long Range)", "🚗", 72.6, 17.0, 220.0),
        EvCar("Hyundai", "Ioniq 5 (Standard)", "🚗", 58.0, 16.5, 100.0),
        EvCar("Hyundai", "Kona Electric", "🚙", 39.2, 15.0, 50.0),
        EvCar("Hyundai", "Creta Electric (Long Range)", "🚙", 51.4, 16.0, 50.0),
        EvCar("Hyundai", "Creta Electric (Standard)", "🚙", 42.0, 15.5, 50.0),
        // ── Mahindra ──────────────────────────────────────────────────────
        EvCar("Mahindra", "XUV400 EV (Pro)", "🚙", 39.4, 15.5, 50.0),
        EvCar("Mahindra", "XUV400 EV (EC)", "🚙", 34.5, 15.0, 50.0),
        EvCar("Mahindra", "BE 6e", "🚗", 79.0, 18.0, 175.0),
        EvCar("Mahindra", "XEV 9e", "🚙", 79.0, 19.0, 175.0),
        EvCar("Mahindra", "XUV 3XO EV", "🚙", 49.0, 16.0, 50.0),
        // ── Kia ───────────────────────────────────────────────────────────
        EvCar("Kia", "EV6 (Long Range AWD)", "🚗", 77.4, 18.0, 233.0),
        EvCar("Kia", "EV6 (Standard)", "🚗", 58.0, 17.0, 100.0),
        EvCar("Kia", "Niro EV", "🚙", 64.8, 16.5, 100.0),
        EvCar("Kia", "EV9", "🚙", 99.8, 21.0, 233.0),
        // ── BYD ───────────────────────────────────────────────────────────
        EvCar("BYD", "Atto 3", "🚙", 60.5, 16.5, 80.0),
        EvCar("BYD", "Seal", "🚗", 82.5, 17.5, 150.0),
        EvCar("BYD", "Sealion 6", "🚙", 87.0, 19.0, 150.0),
        // ── Volvo ─────────────────────────────────────────────────────────
        EvCar("Volvo", "XC40 Recharge", "🚙", 78.0, 20.0, 150.0),
        EvCar("Volvo", "C40 Recharge", "🚗", 78.0, 19.5, 150.0),
        // ── BMW ───────────────────────────────────────────────────────────
        EvCar("BMW", "iX1", "🚙", 64.7, 18.0, 130.0),
        EvCar("BMW", "i4", "🚗", 83.9, 18.5, 200.0),
        EvCar("BMW", "iX", "🚙", 111.5, 21.0, 200.0),
        // ── Mercedes ──────────────────────────────────────────────────────
        EvCar("Mercedes", "EQS 580", "🚗", 107.8, 20.0, 200.0),
        EvCar("Mercedes", "EQB 350", "🚙", 66.5, 18.5, 100.0),
        // ── Audi ──────────────────────────────────────────────────────────
        EvCar("Audi", "e-tron 55", "🚙", 95.0, 22.0, 150.0),
        EvCar("Audi", "Q8 e-tron", "🚙", 106.0, 22.5, 170.0),
        // ── Ola / Ather / TVS (2-wheelers) ────────────────────────────────
        EvCar("Ola", "S1 Pro (Gen 2)", "🛵", 4.0, 3.5, 5.0),
        EvCar("Ola", "S1 Air", "🛵", 2.5, 3.0, 5.0),
        EvCar("Ather", "450X Gen 3", "🛵", 3.7, 3.2, 6.0),
        EvCar("Ather", "Rizta", "🛵", 3.7, 3.0, 6.0),
        EvCar("TVS", "iQube ST", "🛵", 5.1, 3.5, 5.0),
        EvCar("Bajaj", "Chetak Premium", "🛵", 3.0, 3.0, 5.0),
        EvCar("Hero", "Vida V1 Pro", "🛵", 3.94, 3.2, 5.0)
    )

    val chargingStations = listOf(
        ChargingStation("1","Tata Power - Anna Nagar","Anna Nagar, Chennai - 600040","Chennai","Tata Power",4,4,
            listOf(Charger("150kW","₹17.5/kWh"),Charger("50kW","₹14/kWh")),
            listOf("Mall","Food Court","Parking"),4.7,13.0827,80.2107, StationType.City),
        ChargingStation("2","Tata Power - Adyar","LB Road, Adyar, Chennai - 600020","Chennai","Tata Power",2,2,
            listOf(Charger("100kW","₹14.5/kWh")),listOf("Supermarket","Parking"),4.5,13.0012,80.2565, StationType.City),
        ChargingStation("3","Statiq - T Nagar","Pondy Bazaar, T Nagar, Chennai - 600017","Chennai","Statiq",3,2,
            listOf(Charger("60kW","₹13/kWh"),Charger("22kW","₹10/kWh")),listOf("Shopping","Cafe"),4.3,13.0418,80.2341, StationType.City),
        ChargingStation("4","Relux Electric - Porur","Mount Poonamallee Road, Porur, Chennai","Chennai","Relux Electric",2,2,
            listOf(Charger("150kW","₹17.5/kWh"),Charger("100kW","₹14.5/kWh")),listOf("Shopping Complex","Food Court"),4.8,13.0358,80.1573, StationType.City),
        ChargingStation("5","ChargeZone - OMR","Old Mahabalipuram Road, Sholinganallur","Chennai","ChargeZone",4,3,
            listOf(Charger("150kW","₹16/kWh"),Charger("50kW","₹13/kWh")),listOf("IT Park","Cafe","Parking"),4.6,12.9010,80.2279, StationType.City),
        ChargingStation("6","Zeon - Tambaram","GST Road, Tambaram, Chennai - 600045","Chennai","Zeon Charging",2,1,
            listOf(Charger("60kW","₹13.5/kWh")),listOf("Petrol Bunk","Parking"),4.1,12.9249,80.1000, StationType.Highway),
        ChargingStation("7","Tata Power - RS Puram","DB Road, RS Puram, Coimbatore - 641002","Coimbatore","Tata Power",3,3,
            listOf(Charger("100kW","₹15/kWh"),Charger("50kW","₹13/kWh")),listOf("Mall","Parking"),4.5,11.0168,76.9558, StationType.City),
        ChargingStation("8","Statiq - Gandhipuram","Cross Cut Road, Gandhipuram, Coimbatore","Coimbatore","Statiq",2,2,
            listOf(Charger("60kW","₹13/kWh")),listOf("Bus Stand","Cafe"),4.2,11.0168,76.9558, StationType.City),
        ChargingStation("9","ChargeZone - Avinashi Road","Avinashi Road, Coimbatore - 641014","Coimbatore","ChargeZone",4,4,
            listOf(Charger("150kW","₹16/kWh"),Charger("100kW","₹14/kWh")),listOf("Hotel","Parking"),4.7,11.0300,76.9800, StationType.City),
        ChargingStation("10","Tata Power - Anna Nagar Madurai","Anna Nagar, Madurai - 625020","Madurai","Tata Power",2,2,
            listOf(Charger("100kW","₹15/kWh")),listOf("Mall","Parking"),4.4,9.9252,78.1198, StationType.City),
        ChargingStation("11","Statiq - Bypass Road Madurai","Madurai Bypass Road, Madurai - 625010","Madurai","Statiq",3,2,
            listOf(Charger("60kW","₹13/kWh"),Charger("22kW","₹10/kWh")),listOf("Petrol Bunk","Parking"),4.0,9.9195,78.1300, StationType.Highway),
        ChargingStation("12","Zeon - Trichy Road","Trichy Main Road, Madurai","Madurai","Zeon Charging",2,1,
            listOf(Charger("60kW","₹13.5/kWh")),listOf("Highway Stop","Parking"),3.9,9.9500,78.1600, StationType.Highway),
        ChargingStation("13","Tata Power - Thillai Nagar","Thillai Nagar, Trichy - 620018","Trichy","Tata Power",2,2,
            listOf(Charger("100kW","₹15/kWh")),listOf("Mall","Parking"),4.3,10.7905,78.7047, StationType.City),
        ChargingStation("14","ChargeZone - Krishnagiri","NH44, Krishnagiri - 635001","Salem","ChargeZone",4,3,
            listOf(Charger("150kW","₹16/kWh"),Charger("100kW","₹14/kWh")),listOf("Highway","Restaurant","Parking"),4.6,12.5266,78.2138, StationType.Highway),
        ChargingStation("15","Statiq - Salem Steel Plant Road","Steel Plant Road, Salem - 636013","Salem","Statiq",2,2,
            listOf(Charger("60kW","₹13/kWh")),listOf("Parking"),4.1,11.6643,78.1460, StationType.City),
        ChargingStation("16","Zeon - Tindivanam","NH45, Tindivanam - 604001","Vellore","Zeon Charging",3,2,
            listOf(Charger("60kW","₹13.5/kWh"),Charger("22kW","₹10/kWh")),listOf("Highway","Dhaba"),4.0,12.2333,79.6500, StationType.Highway),
        ChargingStation("17","Tata Power - Vellore","Katpadi Road, Vellore - 632004","Vellore","Tata Power",2,2,
            listOf(Charger("100kW","₹15/kWh")),listOf("Mall","Parking"),4.2,12.9165,79.1325, StationType.City),
        ChargingStation("18","Relux - Erode","Brough Road, Erode - 638001","Erode","Relux Electric",2,1,
            listOf(Charger("100kW","₹15/kWh")),listOf("Parking"),3.8,11.3410,77.7172, StationType.City),
        ChargingStation("19","ChargeZone - Thanjavur","Medical College Road, Thanjavur - 613004","Thanjavur","ChargeZone",2,2,
            listOf(Charger("60kW","₹13/kWh")),listOf("Hospital","Parking"),4.1,10.7870,79.1378, StationType.City),
        ChargingStation("20","Statiq - Tirunelveli","Palayamkottai Road, Tirunelveli - 627002","Tirunelveli","Statiq",2,2,
            listOf(Charger("60kW","₹13/kWh")),listOf("Mall","Parking"),4.0,8.7139,77.7567, StationType.City)
    )

    val networks = listOf(
        ChargingNetwork("tata","Tata Power","⚡","1,200+ stations","Fast & Ultra-fast",0xFF1565C0),
        ChargingNetwork("statiq","Statiq","🔋","800+ stations","City & Highway",0xFF2E7D32),
        ChargingNetwork("chargezone","ChargeZone","⚡","600+ stations","Ultra-fast 150kW",0xFFE65100),
        ChargingNetwork("zeon","Zeon Charging","🔌","400+ stations","Highway network",0xFF6A1B9A),
        ChargingNetwork("relux","Relux Electric","⚡","300+ stations","Premium stations",0xFFC62828)
    )

    val serviceCenters = listOf(
        ServiceCenter("1","Tata EV Service - Guindy","Tata","Chennai","Industrial Estate, Guindy, Chennai - 600032","+91 44 2234 5678","8:30AM-6:30PM Mon-Sat", listOf("Battery Health","Software Update","Full Service"),13.0067,80.2206),
        ServiceCenter("2","Tata EV Service - Coimbatore","Tata","Coimbatore","Avinashi Road, Coimbatore - 641014","+91 422 234 5678","8:30AM-6:30PM Mon-Sat", listOf("Battery Health","Full Service"),11.0168,76.9558),
        ServiceCenter("3","MG EV Service - Anna Salai","MG","Chennai","Anna Salai, Chennai - 600002","+91 44 2852 1234","9AM-7PM Mon-Sat", listOf("Battery Diagnostics","Software Update","Full Service"),13.0569,80.2425),
        ServiceCenter("4","MG EV Service - Madurai","MG","Madurai","Bypass Road, Madurai - 625010","+91 452 234 5678","9AM-7PM Mon-Sat", listOf("Battery Diagnostics","Full Service"),9.9195,78.1300),
        ServiceCenter("5","Hyundai EV Service - Adyar","Hyundai","Chennai","LB Road, Adyar, Chennai - 600020","+91 44 2441 5678","8:30AM-6:30PM Mon-Sat", listOf("Battery Health","Software Update","Full Service"),13.0012,80.2565),
        ServiceCenter("6","Hyundai EV Service - Trichy","Hyundai","Trichy","Salai Road, Trichy - 620001","+91 431 234 5678","8:30AM-6:30PM Mon-Sat", listOf("Battery Health","Full Service"),10.7905,78.7047),
        ServiceCenter("7","Mahindra EV Service - Ambattur","Mahindra","Chennai","Ambattur Industrial Estate, Chennai - 600058","+91 44 2635 5678","9AM-6PM Mon-Sat", listOf("Battery Check","Full Service"),13.1143,80.1548),
        ServiceCenter("8","Mahindra EV Service - Salem","Mahindra","Salem","Omalur Road, Salem - 636004","+91 427 234 5678","9AM-6PM Mon-Sat", listOf("Battery Check","Full Service"),11.6643,78.1460),
        ServiceCenter("9","Ola EV Service - Velachery","Ola","Chennai","Velachery Main Road, Chennai - 600042","+91 44 4567 8901","10AM-7PM Mon-Sun", listOf("Software Update","Battery Check","Full Service"),12.9815,80.2180),
        ServiceCenter("10","Ola EV Service - Coimbatore","Ola","Coimbatore","Trichy Road, Coimbatore - 641005","+91 422 456 7890","10AM-7PM Mon-Sun", listOf("Software Update","Full Service"),11.0168,76.9558)
    )

    val communityContacts = listOf(
        CommunityContact("1","Rajesh Kumar","Tata EV Mechanic","9876543210", ContactCategory.Mechanic,"Chennai"),
        CommunityContact("2","Suresh Babu","MG Certified Mechanic","9865432109", ContactCategory.Mechanic,"Coimbatore"),
        CommunityContact("3","Murugan S","Hyundai EV Mechanic","9754321098", ContactCategory.Mechanic,"Madurai"),
        CommunityContact("4","Karthik R","Tata Nexon EV Showroom","9643210987", ContactCategory.ShowroomStaff,"Chennai"),
        CommunityContact("5","Priya Devi","MG ZS EV Showroom","9532109876", ContactCategory.ShowroomStaff,"Trichy"),
        CommunityContact("6","Anand V","Mahindra XUV400 Showroom","9421098765", ContactCategory.ShowroomStaff,"Salem"),
        CommunityContact("7","Vijay EV Owner","Tata Nexon EV Owner","9310987654", ContactCategory.EVOwner,"Chennai"),
        CommunityContact("8","Deepa M","MG ZS EV Owner","9209876543", ContactCategory.EVOwner,"Coimbatore"),
        CommunityContact("9","Senthil K","Ola S1 Pro Owner","9198765432", ContactCategory.EVOwner,"Madurai"),
        CommunityContact("10","Lakshmi R","Hyundai Ioniq5 Owner","9087654321", ContactCategory.EVOwner,"Vellore")
    )

    // ── City coordinates (lat, lng) ──────────────────────────────────────────
    private val cityCoords = mapOf(
        "Chennai"     to Pair(13.0827, 80.2707),
        "Coimbatore"  to Pair(11.0168, 76.9558),
        "Madurai"     to Pair(9.9252,  78.1198),
        "Trichy"      to Pair(10.7905, 78.7047),
        "Salem"       to Pair(11.6643, 78.1460),
        "Tirunelveli" to Pair(8.7139,  77.7567),
        "Vellore"     to Pair(12.9165, 79.1325),
        "Erode"       to Pair(11.3410, 77.7172),
        "Thanjavur"   to Pair(10.7870, 79.1378),
        "Dindigul"    to Pair(10.3673, 77.9803)
    )

    // ── Road distance matrix (km) between city pairs ─────────────────────────
    // Symmetric — stored once, looked up both ways
    private val distanceMatrix = mapOf(
        "CHENNAI|COIMBATORE"   to 495, "CHENNAI|MADURAI"      to 460,
        "CHENNAI|TRICHY"       to 320, "CHENNAI|SALEM"        to 340,
        "CHENNAI|TIRUNELVELI"  to 630, "CHENNAI|VELLORE"      to 140,
        "CHENNAI|ERODE"        to 400, "CHENNAI|THANJAVUR"    to 310,
        "CHENNAI|DINDIGUL"     to 420,
        "COIMBATORE|MADURAI"   to 210, "COIMBATORE|TRICHY"    to 220,
        "COIMBATORE|SALEM"     to 160, "COIMBATORE|TIRUNELVELI" to 320,
        "COIMBATORE|VELLORE"   to 360, "COIMBATORE|ERODE"     to 65,
        "COIMBATORE|THANJAVUR" to 290, "COIMBATORE|DINDIGUL"  to 115,
        "MADURAI|TRICHY"       to 140, "MADURAI|SALEM"        to 230,
        "MADURAI|TIRUNELVELI"  to 160, "MADURAI|VELLORE"      to 330,
        "MADURAI|ERODE"        to 200, "MADURAI|THANJAVUR"    to 155,
        "MADURAI|DINDIGUL"     to 65,
        "TRICHY|SALEM"         to 160, "TRICHY|TIRUNELVELI"   to 280,
        "TRICHY|VELLORE"       to 200, "TRICHY|ERODE"         to 160,
        "TRICHY|THANJAVUR"     to 55,  "TRICHY|DINDIGUL"      to 100,
        "SALEM|TIRUNELVELI"    to 380, "SALEM|VELLORE"        to 200,
        "SALEM|ERODE"          to 60,  "SALEM|THANJAVUR"      to 215,
        "SALEM|DINDIGUL"       to 165,
        "TIRUNELVELI|VELLORE"  to 490, "TIRUNELVELI|ERODE"    to 310,
        "TIRUNELVELI|THANJAVUR" to 270,"TIRUNELVELI|DINDIGUL" to 200,
        "VELLORE|ERODE"        to 270, "VELLORE|THANJAVUR"    to 270,
        "VELLORE|DINDIGUL"     to 300,
        "ERODE|THANJAVUR"      to 220, "ERODE|DINDIGUL"       to 120,
        "THANJAVUR|DINDIGUL"   to 155
    )

    // ── Charging stations along each corridor with distance from first city ──
    // Each entry: stationName, distFromCity1, pricePerKwh
    data class CorridorStation(val name: String, val distFromA: Int, val pricePerKwh: Double)

    private val corridorStations = mapOf(
        "CHENNAI|COIMBATORE"   to listOf(
            CorridorStation("Zeon - Tambaram",          30,  13.5),
            CorridorStation("ChargeZone - Krishnagiri", 160, 16.0),
            CorridorStation("Statiq - Salem",           340, 13.0),
            CorridorStation("Relux - Erode",            430, 15.0)
        ),
        "CHENNAI|MADURAI"      to listOf(
            CorridorStation("Zeon - Tambaram",          30,  13.5),
            CorridorStation("Zeon - Tindivanam",        120, 13.5),
            CorridorStation("Tata Power - Trichy",      280, 15.0),
            CorridorStation("Statiq - Dindigul",        390, 13.0)
        ),
        "CHENNAI|TRICHY"       to listOf(
            CorridorStation("Zeon - Tambaram",          30,  13.5),
            CorridorStation("Zeon - Tindivanam",        120, 13.5),
            CorridorStation("Statiq - Villupuram",      200, 13.0)
        ),
        "CHENNAI|SALEM"        to listOf(
            CorridorStation("Zeon - Tambaram",          30,  13.5),
            CorridorStation("ChargeZone - Krishnagiri", 160, 16.0)
        ),
        "CHENNAI|TIRUNELVELI"  to listOf(
            CorridorStation("Zeon - Tambaram",          30,  13.5),
            CorridorStation("Zeon - Tindivanam",        120, 13.5),
            CorridorStation("Tata Power - Trichy",      280, 15.0),
            CorridorStation("Statiq - Madurai",         400, 13.0),
            CorridorStation("Relux - Kovilpatti",       540, 15.0)
        ),
        "CHENNAI|VELLORE"      to listOf(
            CorridorStation("Tata Power - Vellore",     120, 15.0)
        ),
        "CHENNAI|ERODE"        to listOf(
            CorridorStation("Zeon - Tambaram",          30,  13.5),
            CorridorStation("ChargeZone - Krishnagiri", 160, 16.0),
            CorridorStation("Statiq - Salem",           340, 13.0)
        ),
        "CHENNAI|THANJAVUR"    to listOf(
            CorridorStation("Zeon - Tambaram",          30,  13.5),
            CorridorStation("Zeon - Tindivanam",        120, 13.5),
            CorridorStation("Statiq - Villupuram",      200, 13.0)
        ),
        "CHENNAI|DINDIGUL"     to listOf(
            CorridorStation("Zeon - Tambaram",          30,  13.5),
            CorridorStation("Zeon - Tindivanam",        120, 13.5),
            CorridorStation("Tata Power - Trichy",      280, 15.0)
        ),
        "COIMBATORE|MADURAI"   to listOf(
            CorridorStation("ChargeZone - Dindigul",    115, 16.0)
        ),
        "COIMBATORE|TRICHY"    to listOf(
            CorridorStation("Relux - Erode",            65,  15.0),
            CorridorStation("Statiq - Karur",           150, 13.0)
        ),
        "COIMBATORE|SALEM"     to listOf(
            CorridorStation("Relux - Erode",            65,  15.0)
        ),
        "COIMBATORE|TIRUNELVELI" to listOf(
            CorridorStation("ChargeZone - Dindigul",    115, 16.0),
            CorridorStation("Statiq - Madurai",         210, 13.0)
        ),
        "COIMBATORE|VELLORE"   to listOf(
            CorridorStation("Relux - Erode",            65,  15.0),
            CorridorStation("ChargeZone - Krishnagiri", 200, 16.0)
        ),
        "COIMBATORE|ERODE"     to listOf<CorridorStation>(),
        "COIMBATORE|THANJAVUR" to listOf(
            CorridorStation("Relux - Erode",            65,  15.0),
            CorridorStation("Statiq - Karur",           150, 13.0)
        ),
        "COIMBATORE|DINDIGUL"  to listOf(
            CorridorStation("ChargeZone - Dindigul",    115, 16.0)
        ),
        "MADURAI|TRICHY"       to listOf(
            CorridorStation("Statiq - Dindigul",        65,  13.0)
        ),
        "MADURAI|SALEM"        to listOf(
            CorridorStation("Statiq - Dindigul",        65,  13.0),
            CorridorStation("Relux - Erode",            165, 15.0)
        ),
        "MADURAI|TIRUNELVELI"  to listOf(
            CorridorStation("Relux - Kovilpatti",       120, 15.0)
        ),
        "MADURAI|VELLORE"      to listOf(
            CorridorStation("Statiq - Dindigul",        65,  13.0),
            CorridorStation("Tata Power - Trichy",      140, 15.0),
            CorridorStation("Zeon - Tindivanam",        270, 13.5)
        ),
        "MADURAI|ERODE"        to listOf(
            CorridorStation("Statiq - Dindigul",        65,  13.0)
        ),
        "MADURAI|THANJAVUR"    to listOf(
            CorridorStation("Tata Power - Trichy",      140, 15.0)
        ),
        "MADURAI|DINDIGUL"     to listOf<CorridorStation>(),
        "TRICHY|SALEM"         to listOf(
            CorridorStation("Statiq - Karur",           80,  13.0)
        ),
        "TRICHY|TIRUNELVELI"   to listOf(
            CorridorStation("Statiq - Madurai",         140, 13.0)
        ),
        "TRICHY|VELLORE"       to listOf(
            CorridorStation("Zeon - Tindivanam",        130, 13.5)
        ),
        "TRICHY|ERODE"         to listOf(
            CorridorStation("Statiq - Karur",           80,  13.0)
        ),
        "TRICHY|THANJAVUR"     to listOf<CorridorStation>(),
        "TRICHY|DINDIGUL"      to listOf(
            CorridorStation("Statiq - Dindigul",        100, 13.0)
        ),
        "SALEM|TIRUNELVELI"    to listOf(
            CorridorStation("Statiq - Dindigul",        165, 13.0),
            CorridorStation("Statiq - Madurai",         230, 13.0)
        ),
        "SALEM|VELLORE"        to listOf(
            CorridorStation("ChargeZone - Krishnagiri", 100, 16.0)
        ),
        "SALEM|ERODE"          to listOf<CorridorStation>(),
        "SALEM|THANJAVUR"      to listOf(
            CorridorStation("Statiq - Karur",           130, 13.0)
        ),
        "SALEM|DINDIGUL"       to listOf(
            CorridorStation("Statiq - Dindigul",        165, 13.0)
        ),
        "TIRUNELVELI|VELLORE"  to listOf(
            CorridorStation("Statiq - Madurai",         160, 13.0),
            CorridorStation("Tata Power - Trichy",      280, 15.0),
            CorridorStation("Zeon - Tindivanam",        410, 13.5)
        ),
        "TIRUNELVELI|ERODE"    to listOf(
            CorridorStation("Statiq - Madurai",         160, 13.0),
            CorridorStation("Statiq - Dindigul",        200, 13.0)
        ),
        "TIRUNELVELI|THANJAVUR" to listOf(
            CorridorStation("Statiq - Madurai",         160, 13.0)
        ),
        "TIRUNELVELI|DINDIGUL" to listOf(
            CorridorStation("Relux - Kovilpatti",       80,  15.0)
        ),
        "VELLORE|ERODE"        to listOf(
            CorridorStation("ChargeZone - Krishnagiri", 70,  16.0),
            CorridorStation("Statiq - Salem",           200, 13.0)
        ),
        "VELLORE|THANJAVUR"    to listOf(
            CorridorStation("Zeon - Tindivanam",        20,  13.5),
            CorridorStation("Tata Power - Trichy",      200, 15.0)
        ),
        "VELLORE|DINDIGUL"     to listOf(
            CorridorStation("Zeon - Tindivanam",        20,  13.5),
            CorridorStation("Tata Power - Trichy",      200, 15.0),
            CorridorStation("Statiq - Dindigul",        280, 13.0)
        ),
        "ERODE|THANJAVUR"      to listOf(
            CorridorStation("Statiq - Karur",           100, 13.0)
        ),
        "ERODE|DINDIGUL"       to listOf(
            CorridorStation("ChargeZone - Dindigul",    120, 16.0)
        ),
        "THANJAVUR|DINDIGUL"   to listOf(
            CorridorStation("Tata Power - Trichy",      55,  15.0)
        )
    )

    private fun getDistanceKm(a: String, b: String): Int {
        val key1 = "${a.uppercase()}|${b.uppercase()}"
        val key2 = "${b.uppercase()}|${a.uppercase()}"
        return distanceMatrix[key1] ?: distanceMatrix[key2] ?: run {
            // Fallback: haversine straight-line × 1.3 road factor
            val c1 = cityCoords[a] ?: return@run 200
            val c2 = cityCoords[b] ?: return@run 200
            val dLat = Math.toRadians(c2.first - c1.first)
            val dLon = Math.toRadians(c2.second - c1.second)
            val a2 = Math.sin(dLat/2).let { it*it } +
                     Math.cos(Math.toRadians(c1.first)) * Math.cos(Math.toRadians(c2.first)) *
                     Math.sin(dLon/2).let { it*it }
            (6371 * 2 * Math.atan2(Math.sqrt(a2), Math.sqrt(1-a2)) * 1.3).toInt()
        }
    }

    private fun getCorridorStations(a: String, b: String): List<CorridorStation> {
        val key1 = "${a.uppercase()}|${b.uppercase()}"
        val key2 = "${b.uppercase()}|${a.uppercase()}"
        val fwd = corridorStations[key1]
        if (fwd != null) return fwd
        // Reverse: flip distances
        val rev = corridorStations[key2] ?: return emptyList()
        val totalDist = getDistanceKm(a, b)
        return rev.map { it.copy(distFromA = totalDist - it.distFromA) }
            .sortedBy { it.distFromA }
            .filter { it.distFromA > 0 }
    }

    fun planTrip(from: String, to: String, batteryPct: Int, vehicle: EvCar): TripResult {
        val totalDistKm      = getDistanceKm(from, to)
        val avgSpeedKmh      = 75  // realistic highway average
        val baseDurMin       = (totalDistKm.toDouble() / avgSpeedKmh * 60).toInt()

        val batteryKwh       = vehicle.batteryKwh
        val consumptionPerKm = vehicle.consumptionKwhPer100km / 100.0
        val safeMinKwh       = batteryKwh * 0.10   // 10% hard floor
        val chargeTargetKwh  = batteryKwh * 0.80   // charge to 80%
        val chargerKw        = vehicle.maxChargerKw.coerceAtMost(60.0)

        var currentKwh   = batteryKwh * batteryPct / 100.0
        var prevDistKm   = 0
        val stops        = mutableListOf<ChargingStop>()
        var totalCostRs  = 0
        var totalChargeMin = 0

        val corridor = getCorridorStations(from, to)

        for (station in corridor) {
            val segKm        = station.distFromA - prevDistKm
            if (segKm <= 0) continue
            val energyNeeded = segKm * consumptionPerKm

            if (currentKwh - energyNeeded < safeMinKwh) {
                val arrivalKwh  = currentKwh - energyNeeded
                val energyToAdd = chargeTargetKwh - arrivalKwh
                val costRs      = (energyToAdd * station.pricePerKwh).toInt()
                val chargeMin   = ((energyToAdd / chargerKw) * 60).toInt().coerceAtLeast(10)

                stops.add(ChargingStop(station.name, station.distFromA, chargeMin, costRs))
                totalCostRs    += costRs
                totalChargeMin += chargeMin
                currentKwh      = chargeTargetKwh
            } else {
                currentKwh -= energyNeeded
            }
            prevDistKm = station.distFromA
        }

        // Final leg
        val finalKm = totalDistKm - prevDistKm
        currentKwh -= finalKm * consumptionPerKm

        val batteryAfterPct = ((currentKwh / batteryKwh) * 100).toInt().coerceIn(0, 100)
        val totalEnergyKwh  = (totalDistKm * consumptionPerKm).toInt()
        val totalDurMin     = baseDurMin + totalChargeMin

        return TripResult(from, to, totalDistKm, totalDurMin, totalCostRs, batteryAfterPct, totalEnergyKwh, stops)
    }

    val defaultVehicle = evCars.first { it.brand == "Tata" && it.model.startsWith("Nexon EV (Long") }
}
