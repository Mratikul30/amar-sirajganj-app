package com.example.data

import com.example.data.model.BloodDonor
import com.example.data.model.CommunityPost
import com.example.data.model.EmergencyService
import com.example.data.model.EmergencyType
import com.example.data.model.HealthService
import com.example.data.model.HealthType
import com.example.data.model.HeritagePlace
import com.example.data.model.HeroSlide
import com.example.data.model.ItemReview
import com.example.data.model.MatchStatus
import com.example.data.model.PendingSubmission
import com.example.data.model.SportType
import com.example.data.model.SportsEvent
import com.example.data.model.SubmissionCategory
import com.example.data.model.TransportMode
import com.example.data.model.TransportSchedule

object DemoDataProvider {

    val emergencyServices: List<EmergencyService> = listOf(
        EmergencyService(
            id = "em-999",
            name = "জাতীয় জরুরি সেবা",
            type = EmergencyType.NATIONAL_HOTLINE,
            phone = "999",
            upazila = "সব উপজেলা",
            address = "পুলিশ, ফায়ার সার্ভিস ও অ্যাম্বুলেন্স (২৪ ঘণ্টা)",
            isNational = true
        ),
        EmergencyService(
            id = "em-333",
            name = "সরকারি তথ্য ও সেবা",
            type = EmergencyType.NATIONAL_HOTLINE,
            phone = "333",
            upazila = "সব উপজেলা",
            address = "জাতীয় কল সেন্টার (২৪ ঘণ্টা)",
            isNational = true
        ),
        EmergencyService(
            id = "em-16263",
            name = "স্বাস্থ্য বাতায়ন",
            type = EmergencyType.NATIONAL_HOTLINE,
            phone = "16263",
            upazila = "সব উপজেলা",
            address = "চিকিৎসকের পরামর্শ ও সরকারি অ্যাম্বুলেন্স",
            isNational = true
        ),
        EmergencyService(
            id = "em-p1",
            name = "সিরাজগঞ্জ সদর মডেল থানা",
            type = EmergencyType.POLICE,
            phone = "01320-128275",
            upazila = "সিরাজগঞ্জ সদর",
            address = "থানা রোড, সিরাজগঞ্জ শহর"
        ),
        EmergencyService(
            id = "em-p2",
            name = "উল্লাপাড়া মডেল থানা",
            type = EmergencyType.POLICE,
            phone = "01320-128327",
            upazila = "উল্লাপাড়া",
            address = "উল্লাপাড়া বাজার সংলগ্ন"
        ),
        EmergencyService(
            id = "em-p3",
            name = "শাহজাদপুর থানা",
            type = EmergencyType.POLICE,
            phone = "01320-128353",
            upazila = "শাহজাদপুর",
            address = "শাহজাদপুর উপজেলা সদর"
        ),
        EmergencyService(
            id = "em-p4",
            name = "বেলকুচি থানা",
            type = EmergencyType.POLICE,
            phone = "01320-128301",
            upazila = "বেলকুচি",
            address = "মুকুন্দগাতী, বেলকুচি"
        ),
        EmergencyService(
            id = "em-p5",
            name = "কাজীপুর থানা",
            type = EmergencyType.POLICE,
            phone = "01320-128379",
            upazila = "কাজীপুর",
            address = "কাজীপুর সদর"
        ),
        EmergencyService(
            id = "em-p6",
            name = "রায়গঞ্জ থানা",
            type = EmergencyType.POLICE,
            phone = "01320-128405",
            upazila = "রায়গঞ্জ",
            address = "ধানগড়া, রায়গঞ্জ"
        ),
        EmergencyService(
            id = "em-p7",
            name = "তাড়াশ থানা",
            type = EmergencyType.POLICE,
            phone = "01320-128431",
            upazila = "তাড়াশ",
            address = "তাড়াশ সদর রোড"
        ),
        EmergencyService(
            id = "em-p8",
            name = "কামারখন্দ থানা",
            type = EmergencyType.POLICE,
            phone = "01320-128457",
            upazila = "কামারখন্দ",
            address = "জামতৈল, কামারখন্দ"
        ),
        EmergencyService(
            id = "em-p9",
            name = "চৌহালী থানা",
            type = EmergencyType.POLICE,
            phone = "01320-128483",
            upazila = "চৌহালী",
            address = "খাসকাউলিয়া, চৌহালী"
        ),
        EmergencyService(
            id = "em-f1",
            name = "সিরাজগঞ্জ ফায়ার সার্ভিস ও সিভিল ডিফেন্স",
            type = EmergencyType.FIRE_SERVICE,
            phone = "01730-002375",
            upazila = "সিরাজগঞ্জ সদর",
            address = "এস.এস রোড, সিরাজগঞ্জ"
        ),
        EmergencyService(
            id = "em-f2",
            name = "শাহজাদপুর ফায়ার সার্ভিস স্টেশন",
            type = EmergencyType.FIRE_SERVICE,
            phone = "01730-002379",
            upazila = "শাহজাদপুর",
            address = "বগুড়া-নগরবাড়ী মহাসড়ক, শাহজাদপুর"
        ),
        EmergencyService(
            id = "em-f3",
            name = "উল্লাপাড়া ফায়ার সার্ভিস স্টেশন",
            type = EmergencyType.FIRE_SERVICE,
            phone = "01730-002382",
            upazila = "উল্লাপাড়া",
            address = "শ্যামলীপাড়া, উল্লাপাড়া"
        ),
        EmergencyService(
            id = "em-a1",
            name = "সদর হাসপাতাল সরকারি অ্যাম্বুলেন্স",
            type = EmergencyType.AMBULANCE,
            phone = "01711-002510",
            upazila = "সিরাজগঞ্জ সদর",
            address = "২৫০ শয্যা জেনারেল হাসপাতাল প্রাঙ্গণ"
        ),
        EmergencyService(
            id = "em-a2",
            name = "খাজা ইউনুস আলী অ্যাম্বুলেন্স সেবা",
            type = EmergencyType.AMBULANCE,
            phone = "01716-298422",
            upazila = "বেলকুচি",
            address = "এনায়েতপুর, সিরাজগঞ্জ (২৪ ঘণ্টা)"
        ),
        EmergencyService(
            id = "em-e1",
            name = "সিরাজগঞ্জ পল্লী বিদ্যুৎ অভিযোগ কেন্দ্র",
            type = EmergencyType.ELECTRICITY,
            phone = "01769-400219",
            upazila = "উল্লাপাড়া",
            address = "শিয়ালকোল ও উল্লাপাড়া জোনাল অফিস"
        ),
        EmergencyService(
            id = "em-e2",
            name = "নেসকো (NESCO) বিদ্যুৎ অভিযোগ কেন্দ্র",
            type = EmergencyType.ELECTRICITY,
            phone = "01708-139420",
            upazila = "সিরাজগঞ্জ সদর",
            address = "বিদ্যুৎ ভবন, সিরাজগঞ্জ শহর"
        )
    )

    val healthServices: List<HealthService> = listOf(
        HealthService(
            id = "hs-1",
            name = "সিরাজগঞ্জ ২৫০ শয্যা জেনারেল হাসপাতাল",
            type = HealthType.HOSPITAL,
            specialty = "সরকারি জেলা হাসপাতাল — জরুরি বিভাগ ২৪ ঘণ্টা",
            chamberTime = "সর্বক্ষণ খোলা (বহির্বিভাগ: সকাল ৮টা – দুপুর ২:৩০)",
            phone = "01730-324778",
            upazila = "সিরাজগঞ্জ সদর",
            address = "হাসপাতাল রোড, সিরাজগঞ্জ সদর"
        ),
        HealthService(
            id = "hs-2",
            name = "খাজা ইউনুস আলী মেডিকেল কলেজ ও হাসপাতাল",
            type = HealthType.HOSPITAL,
            specialty = "হৃদরোগ, ক্যান্সার, নিউরোসার্জারি ও মাল্টি-স্পেশালিটি",
            chamberTime = "জরুরি বিভাগ ২৪ ঘণ্টা খোলা",
            phone = "01716-298420",
            upazila = "বেলকুচি",
            address = "এনায়েতপুর শরীফ, সিরাজগঞ্জ"
        ),
        HealthService(
            id = "hs-3",
            name = "উল্লাপাড়া উপজেলা স্বাস্থ্য কমপ্লেক্স",
            type = HealthType.HOSPITAL,
            specialty = "সরকারি উপজেলা হাসপাতাল ও মাতৃস্বাস্থ্য সেবা",
            chamberTime = "জরুরি বিভাগ ২৪ ঘণ্টা",
            phone = "01730-324782",
            upazila = "উল্লাপাড়া",
            address = "উল্লাপাড়া সদর"
        ),
        HealthService(
            id = "hs-4",
            name = "শাহজাদপুর উপজেলা স্বাস্থ্য কমপ্লেক্স",
            type = HealthType.HOSPITAL,
            specialty = "সরকারি চিকিৎসা ও জরুরি প্রসূতি সেবা",
            chamberTime = "জরুরি বিভাগ ২৪ ঘণ্টা",
            phone = "01730-324784",
            upazila = "শাহজাদপুর",
            address = "দ্বারিয়াপুর, শাহজাদপুর"
        ),
        HealthService(
            id = "hs-5",
            name = "ডা. মো. আব্দুল্লাহ আল মামুন",
            type = HealthType.DOCTOR,
            specialty = "মেডিসিন ও হৃদরোগ বিশেষজ্ঞ (এমবিবিএস, এফসিপিএস)",
            chamberTime = "বিকাল ৪টা – রাত ৮:৩০ (শুক্রবার বন্ধ)",
            phone = "01712-445810",
            upazila = "সিরাজগঞ্জ সদর",
            address = "মেডিনোভা ডায়াগনস্টিক, এস.এস রোড"
        ),
        HealthService(
            id = "hs-6",
            name = "ডা. ফারজানা ইয়াসমিন",
            type = HealthType.DOCTOR,
            specialty = "গাইনী ও প্রসূতি রোগ বিশেষজ্ঞ (এমবিবিএস, ডিজিও)",
            chamberTime = "সকাল ১০টা – দুপুর ২টা ও বিকাল ৫টা – রাত ৮টা",
            phone = "01715-662034",
            upazila = "শাহজাদপুর",
            address = "পপুলার কনসালটেশন সেন্টার, শাহজাদপুর"
        ),
        HealthService(
            id = "hs-7",
            name = "ডা. তানভীর আহমেদ",
            type = HealthType.DOCTOR,
            specialty = "শিশু ও নবজাতক রোগ বিশেষজ্ঞ (এমবিবিএস, এমডি)",
            chamberTime = "বিকাল ৩:৩০ – রাত ৭:৩০",
            phone = "01719-338901",
            upazila = "উল্লাপাড়া",
            address = "লাইফলাইন ডায়াগনস্টিক, ঝিকিরা, উল্লাপাড়া"
        ),
        HealthService(
            id = "hs-8",
            name = "ডা. রফিকুল ইসলাম",
            type = HealthType.DOCTOR,
            specialty = "অর্থোপেডিক ও ট্রমা সার্জারি বিশেষজ্ঞ",
            chamberTime = "বিকাল ৫টা – রাত ৯টা (শনি–বৃহস্পতি)",
            phone = "01711-889245",
            upazila = "সিরাজগঞ্জ সদর",
            address = "সেন্ট্রাল হাসপাতাল, মুজিব সড়ক, সিরাজগঞ্জ"
        ),
        HealthService(
            id = "hs-9",
            name = "নূরজাহান মেমোরিয়াল ক্লিনিক",
            type = HealthType.CLINIC,
            specialty = "প্যাথলজি, আল্ট্রাসনোগ্রাম ও ২৪ ঘণ্টা ফার্মেসি",
            chamberTime = "প্রতিদিন সকাল ৭টা – রাত ১১টা",
            phone = "01740-219833",
            upazila = "কাজীপুর",
            address = "সোনামুখী বাজার রোড, কাজীপুর"
        ),
        HealthService(
            id = "hs-10",
            name = "রায়গঞ্জ ডায়াগনস্টিক ও ক্লিনিক",
            type = HealthType.CLINIC,
            specialty = "ডিজিটাল এক্স-রে, ইসিজি ও বিশেষজ্ঞ চেম্বার",
            chamberTime = "প্রতিদিন সকাল ৮টা – রাত ১০টা",
            phone = "01724-550192",
            upazila = "রায়গঞ্জ",
            address = "ধানগড়া বাজার, রায়গঞ্জ"
        )
    )

    val bloodDonors: List<BloodDonor> = listOf(
        BloodDonor(
            id = "bd-1",
            name = "মাহমুদুল হাসান",
            bloodGroup = "O+",
            upazila = "সিরাজগঞ্জ সদর",
            phone = "01711-552109",
            lastDonatedDate = "১২ আগস্ট ২০২৬",
            isAvailable = true
        ),
        BloodDonor(
            id = "bd-2",
            name = "সাদিয়া আফরিন",
            bloodGroup = "A+",
            upazila = "শাহজাদপুর",
            phone = "01819-334210",
            lastDonatedDate = "২০ জুলাই ২০২৬",
            isAvailable = true
        ),
        BloodDonor(
            id = "bd-3",
            name = "তৌহিদুল ইসলাম",
            bloodGroup = "B+",
            upazila = "উল্লাপাড়া",
            phone = "01912-667843",
            lastDonatedDate = "১৫ নভেম্বর ২০২৬",
            isAvailable = false
        ),
        BloodDonor(
            id = "bd-4",
            name = "ইমরান হোসেন",
            bloodGroup = "AB+",
            upazila = "বেলকুচি",
            phone = "01723-990142",
            lastDonatedDate = "০৫ জুন ২০২৬",
            isAvailable = true
        ),
        BloodDonor(
            id = "bd-5",
            name = "নাজমুল হক",
            bloodGroup = "O-",
            upazila = "সিরাজগঞ্জ সদর",
            phone = "01755-821044",
            lastDonatedDate = "১০ মে ২০২৬",
            isAvailable = true
        ),
        BloodDonor(
            id = "bd-6",
            name = "আশিকুর রহমান",
            bloodGroup = "A-",
            upazila = "কাজীপুর",
            phone = "01734-441098",
            lastDonatedDate = "২৮ আগস্ট ২০২৬",
            isAvailable = true
        ),
        BloodDonor(
            id = "bd-7",
            name = "মেহেদী হাসান",
            bloodGroup = "B-",
            upazila = "রায়গঞ্জ",
            phone = "01678-219055",
            lastDonatedDate = "০২ সেপ্টেম্বর ২০২৬",
            isAvailable = true
        ),
        BloodDonor(
            id = "bd-8",
            name = "রুবাইয়াত জান্নাত",
            bloodGroup = "AB-",
            upazila = "তাড়াশ",
            phone = "01790-332177",
            lastDonatedDate = "১৮ অক্টোবর ২০২৬",
            isAvailable = false
        ),
        BloodDonor(
            id = "bd-9",
            name = "শাকিল আহমেদ",
            bloodGroup = "O+",
            upazila = "কামারখন্দ",
            phone = "01766-112904",
            lastDonatedDate = "০৪ জুলাই ২০২৬",
            isAvailable = true
        ),
        BloodDonor(
            id = "bd-10",
            name = "ফয়সাল কবির",
            bloodGroup = "B+",
            upazila = "চৌহালী",
            phone = "01781-776430",
            lastDonatedDate = "১১ জুন ২০২৬",
            isAvailable = true
        )
    )

    val transportSchedules: List<TransportSchedule> = listOf(
        TransportSchedule(
            id = "tr-1",
            name = "সিরাজগঞ্জ এক্সপ্রেস (৭৭৫/৭৭৬)",
            mode = TransportMode.TRAIN,
            route = "সিরাজগঞ্জ বাজার ↔ ঢাকা (কমলাপুর)",
            departureTime = "সিরাজগঞ্জ থেকে সকাল ০৬:০০ | ঢাকা থেকে বিকাল ০৪:১৫",
            stationOrCounter = "সিরাজগঞ্জ বাজার ও জামতৈল স্টেশন",
            phone = "01711-691612",
            upazila = "সিরাজগঞ্জ সদর",
            notes = "সাপ্তাহিক বন্ধ: শনিবার"
        ),
        TransportSchedule(
            id = "tr-2",
            name = "সিল্কসিটি এক্সপ্রেস (৭৫৩/৭৫৪)",
            mode = TransportMode.TRAIN,
            route = "রাজশাহী ↔ উল্লাপাড়া ↔ ঢাকা",
            departureTime = "ঢাকাগামী সকাল ০৯:৪০ | রাজশাহীগামী বিকাল ০৫:০৫",
            stationOrCounter = "উল্লাপাড়া ও শহীদ এম মনসুর আলী স্টেশন",
            phone = "01711-691618",
            upazila = "উল্লাপাড়া",
            notes = "সাপ্তাহিক বন্ধ: রবিবার"
        ),
        TransportSchedule(
            id = "tr-3",
            name = "ধূমকেতু এক্সপ্রেস (৭৬৯/৭৭০)",
            mode = TransportMode.TRAIN,
            route = "রাজশাহী ↔ শহীদ এম মনসুর আলী ↔ ঢাকা",
            departureTime = "ঢাকাগামী রাত ০১:২০ | রাজশাহীগামী সকাল ০৮:১৫",
            stationOrCounter = "শহীদ এম মনসুর আলী স্টেশন",
            phone = "01711-691620",
            upazila = "কামারখন্দ",
            notes = "স্টপ: জামতৈল / মনসুর আলী"
        ),
        TransportSchedule(
            id = "tr-4",
            name = "অভি এন্টারপ্রাইজ (ঢাকা–সিরাজগঞ্জ)",
            mode = TransportMode.BUS,
            route = "সিরাজগঞ্জ ↔ টাঙ্গাইল ↔ ঢাকা (মহাখালী)",
            departureTime = "প্রতি ৩০ মিনিট পর পর (সকাল ০৫:০০ – রাত ১১:০০)",
            stationOrCounter = "চাঁদনী বাজার ও বাজার স্টেশন কাউন্টার",
            phone = "01712-901234",
            upazila = "সিরাজগঞ্জ সদর",
            notes = "এসি ও নন-এসি কোচ উপলব্ধ"
        ),
        TransportSchedule(
            id = "tr-5",
            name = "এসআই এন্টারপ্রাইজ",
            mode = TransportMode.BUS,
            route = "শাহজাদপুর ↔ উল্লাপাড়া ↔ ঢাকা (কল্যাণপুর)",
            departureTime = "সকাল ০৬:০০, সকাল ০৯:০০, দুপুর ০২:৩০, রাত ১০:৩০",
            stationOrCounter = "শাহজাদপুর বাস টার্মিনাল",
            phone = "01715-228910",
            upazila = "শাহজাদপুর",
            notes = "সরাসরি যমুনা সেতু রুট"
        ),
        TransportSchedule(
            id = "tr-6",
            name = "হানিফ / শ্যামলী এন্টারপ্রাইজ",
            mode = TransportMode.BUS,
            route = "ঢাকা ↔ হাটিকুমরুল ↔ বগুড়া / রংপুর",
            departureTime = "সকাল ০৬:৩০ থেকে রাত ১১:৩০ (প্রতি ঘণ্টায়)",
            stationOrCounter = "হাটিকুমরুল গোলচত্বর কাউন্টার",
            phone = "01711-443322",
            upazila = "উল্লাপাড়া",
            notes = "উত্তরবঙ্গের প্রধান ইন্টারচেঞ্জ পয়েন্ট"
        ),
        TransportSchedule(
            id = "tr-7",
            name = "রাজশাহী স্পেশাল (বেলকুচি এক্সপ্রেস)",
            mode = TransportMode.BUS,
            route = "বেলকুচি ↔ সিরাজগঞ্জ ↔ রাজশাহী",
            departureTime = "সকাল ০৭:০০, সকাল ১১:৩০, বিকাল ০৩:০০",
            stationOrCounter = "মুকুন্দগাতী বাসস্ট্যান্ড, বেলকুচি",
            phone = "01728-661209",
            upazila = "বেলকুচি",
            notes = "সরাসরি কোচ সেবা"
        )
    )

    val heritagePlaces: List<HeritagePlace> = listOf(
        HeritagePlace(
            id = "pl-1",
            name = "যমুনা হার্ড পয়েন্ট",
            upazila = "সিরাজগঞ্জ সদর",
            description = "যমুনা নদীর তীরে সূর্যাস্ত, শীতল বাতাস ও নৌকা ভ্রমণের জন্য সিরাজগঞ্জবাসীর সবচেয়ে জনপ্রিয় বিনোদনকেন্দ্র। পরিবার নিয়ে বেড়ানোর আদর্শ স্থান।",
            mapsUrl = "https://www.google.com/maps/search/?api=1&query=Sirajganj+Hard+Point+Bangladesh",
            imageKey = "jamuna_hardpoint",
            categoryTag = "নদীতীর ও বিনোদন"
        ),
        HeritagePlace(
            id = "pl-2",
            name = "রবীন্দ্র কাছারি বাড়ি",
            upazila = "শাহজাদপুর",
            description = "বিশ্বকবি রবীন্দ্রনাথ ঠাকুরের স্মৃতিবিজড়িত ঐতিহাসিক জমিদার বাড়ি। এখানে কবি বহু বিখ্যাত গল্প, কবিতা ও নাটক রচনা করেছেন। বর্তমানে এটি জাদুঘর।",
            mapsUrl = "https://www.google.com/maps/search/?api=1&query=Rabindra+Kachari+Bari+Shahjadpur",
            imageKey = "rabindra_kachari",
            categoryTag = "ঐতিহাসিক জাদুঘর"
        ),
        HeritagePlace(
            id = "pl-3",
            name = "এনায়েতপুর শরীফ",
            upazila = "বেলকুচি",
            description = "আধ্যাত্মিক সাধক হযরত খাজা ইউনুস আলী (রহ.)-এর স্মৃতিবিজড়িত পবিত্র দরবার ও দৃষ্টিনন্দন মসজিদ কমপ্লেক্স। প্রতি বছর লাখো দর্শনার্থীর সমাগম ঘটে।",
            mapsUrl = "https://www.google.com/maps/search/?api=1&query=Enayetpur+Sharif+Sirajganj",
            imageKey = "enayetpur_sharif",
            categoryTag = "ধর্মীয় ঐতিহ্য"
        ),
        HeritagePlace(
            id = "pl-4",
            name = "মাকিমপুর জমিদার বাড়ি",
            upazila = "কামারখন্দ",
            description = "শতবর্ষী প্রাচীন স্থাপত্যকীর্তি ও ঐতিহ্যের সাক্ষী মাকিমপুর জমিদার বাড়ি। ইটের কারুকাজ ও শান্ত গ্রামীণ পরিবেশ ইতিহাসপ্রেমীদের মুগ্ধ করে।",
            mapsUrl = "https://www.google.com/maps/search/?api=1&query=Makimpur+Zamindar+Bari+Sirajganj",
            imageKey = "makimpur_zamindar",
            categoryTag = "প্রাচীন স্থাপত্য"
        ),
        HeritagePlace(
            id = "pl-5",
            name = "সিরাজগঞ্জের তাঁতশিল্প গ্রাম",
            upazila = "বেলকুচি",
            description = "দেশখ্যাত সিরাজগঞ্জের তাঁতের শাড়ি, লুঙ্গি ও গামছার প্রাণকেন্দ্র। বেলকুচি ও শাহজাদপুরের কারিগরদের ঐতিহ্যবাহী বুননশিল্প সরাসরি দেখার সুযোগ রয়েছে।",
            mapsUrl = "https://www.google.com/maps/search/?api=1&query=Belkuchi+Handloom+Village+Sirajganj",
            imageKey = "sirajganj_handloom",
            categoryTag = "লোকশিল্প ও তাঁত"
        )
    )

    val initialPendingSubmissions: List<PendingSubmission> = listOf(
        PendingSubmission(
            id = "sub-1",
            category = SubmissionCategory.HEALTH,
            title = "ডা. কামরুল হাসান (চক্ষু বিশেষজ্ঞ)",
            subtitle = "চক্ষু রোগ ও ফ্যাকো সার্জারি (এমবিবিএস, ডিও)",
            phone = "01718-994321",
            upazila = "সিরাজগঞ্জ সদর",
            addressOrTime = "বিকাল ৪টা – রাত ৮টা, আই কেয়ার সেন্টার",
            submittedByEmail = "citizen.sirajganj@example.com",
            submittedAt = "২৮ ডিসেম্বর ২০২৬",
            isVerified = false
        ),
        PendingSubmission(
            id = "sub-2",
            category = SubmissionCategory.EMERGENCY,
            title = "জামতৈল ২৪ ঘণ্টা অ্যাম্বুলেন্স সার্ভিস",
            subtitle = "অ্যাম্বুলেন্স — অক্সিজেন সুবিধাসহ",
            phone = "01751-209344",
            upazila = "কামারখন্দ",
            addressOrTime = "জামতৈল রেলস্টেশন মোড়",
            submittedByEmail = "helper.kamarkhand@example.com",
            submittedAt = "২৯ ডিসেম্বর ২০২৬",
            isVerified = false
        )
    )

    val communityPosts: List<CommunityPost> = listOf(
        CommunityPost(
            id = "cp-1",
            userId = "demo-user-a",
            authorName = "নাহিদ হাসান",
            upazila = "সিরাজগঞ্জ সদর",
            title = "বিকেলের যমুনা হার্ড পয়েন্টের অসাধারণ পরিবেশ",
            content = "আজ বিকেলে যমুনা হার্ড পয়েন্টে গিয়ে দারুণ সূর্যাস্ত দেখলাম। পরিবার নিয়ে ঘোরার জন্য পরিবেশ এখন অনেক পরিচ্ছন্ন ও সুন্দর। সন্ধ্যার দিকে বাতাস থাকে বেশ ঠান্ডা।",
            localDrawableKey = "jamuna_hardpoint",
            createdAt = "২ ঘণ্টা আগে",
            reportCount = 0
        ),
        CommunityPost(
            id = "cp-2",
            userId = "demo-user-b",
            authorName = "তানজিলা আক্তার",
            upazila = "শাহজাদপুর",
            title = "রবীন্দ্র কাছারি বাড়ি ভ্রমণ তথ্য",
            content = "রবিবার সাপ্তাহিক বন্ধ থাকে, তাই অন্য দিনে সকাল ৯টা থেকে বিকাল ৫টার মধ্যে গেলে শান্ত পরিবেশে পুরো জাদুঘর ও বাগান ঘুরে দেখা যাবে।",
            localDrawableKey = "rabindra_kachari",
            createdAt = "৫ ঘণ্টা আগে",
            reportCount = 0
        ),
        CommunityPost(
            id = "cp-3",
            userId = "demo-user-c",
            authorName = "সাইফুল ইসলাম",
            upazila = "বেলকুচি",
            title = "বেলকুচি তাঁতশিল্পের নতুন শাড়ির সংগ্রহ",
            content = "মুকুন্দগাতী ও সোহাগপুর এলাকায় সরাসরি কারিগরদের কাছ থেকে খাঁটি সুতির তাঁতের শাড়ি ও গামছা সংগ্রহ করা যাচ্ছে। মান খুব ভালো!",
            localDrawableKey = "sirajganj_handloom",
            createdAt = "গতকাল",
            reportCount = 1
        ),
        CommunityPost(
            id = "cp-4",
            userId = "demo-user-d",
            authorName = "মাসুদ রানা",
            upazila = "উল্লাপাড়া",
            title = "সিল্কসিটি এক্সপ্রেস সময়সূচি আপডেট",
            content = "আজ উল্লাপাড়া স্টেশন থেকে ঢাকাগামী সিল্কসিটি এক্সপ্রেস নির্ধারিত সময়েই ছেড়েছে। টিকিট আগে অনলাইনে কেটে নেওয়া ভালো।",
            createdAt = "২ দিন আগে",
            reportCount = 0
        )
    )

    val itemReviews: List<ItemReview> = listOf(
        ItemReview(
            id = "rev-1",
            itemId = "hs-1",
            itemCategory = "HEALTH",
            userId = "u1",
            authorName = "আরিফুল ইসলাম",
            rating = 4,
            comment = "জরুরি বিভাগের সেবা দ্রুত পেয়েছি। চিকিৎসক ও নার্সদের ব্যবহার আন্তরিক।",
            createdAt = "৩ দিন আগে"
        ),
        ItemReview(
            id = "rev-2",
            itemId = "hs-2",
            itemCategory = "HEALTH",
            userId = "u2",
            authorName = "সুমাইয়া খাতুন",
            rating = 5,
            comment = "পরিচ্ছন্ন পরিবেশ এবং উন্নত ডায়াগনস্টিক সুবিধা। দূর থেকেও রোগী আসে।",
            createdAt = "১ সপ্তাহ আগে"
        ),
        ItemReview(
            id = "rev-3",
            itemId = "hs-5",
            itemCategory = "HEALTH",
            userId = "u3",
            authorName = "জাহিদ হাসান",
            rating = 5,
            comment = "খুব মনোযোগ দিয়ে রোগীর কথা শোনেন এবং অপ্রয়োজনীয় টেস্ট দেন না।",
            createdAt = "৫ দিন আগে"
        ),
        ItemReview(
            id = "rev-4",
            itemId = "pl-1",
            itemCategory = "PLACES",
            userId = "u4",
            authorName = "ফারহানা আক্তার",
            rating = 5,
            comment = "সূর্যাস্তের সময় যমুনা নদীর দৃশ্য সত্যিই মন জুড়িয়ে দেয়।",
            createdAt = "৪ দিন আগে"
        ),
        ItemReview(
            id = "rev-5",
            itemId = "tr-1",
            itemCategory = "TRANSPORT",
            userId = "u5",
            authorName = "কামরুল ইসলাম",
            rating = 4,
            comment = "সিরাজগঞ্জবাসীর জন্য ঢাকার সাথে সবচেয়ে আরামদায়ক সরাসরি ট্রেন।",
            createdAt = "১ সপ্তাহ আগে"
        )
    )

    val heroSlides: List<HeroSlide> = listOf(
        HeroSlide(
            id = "slide-1",
            title = "যমুনা হার্ড পয়েন্ট",
            subtitle = "সোনালী সূর্যাস্ত ও শান্ত নদীতীরে ভ্রমণের সেরা ঠিকানা",
            localDrawableKey = "jamuna_hardpoint",
            sortOrder = 0,
            isActive = true
        ),
        HeroSlide(
            id = "slide-2",
            title = "রবীন্দ্র কাছারি বাড়ি, শাহজাদপুর",
            subtitle = "বিশ্বকবির স্মৃতিবিজড়িত ঐতিহাসিক জমিদার বাড়ি ও জাদুঘর",
            localDrawableKey = "rabindra_kachari",
            sortOrder = 1,
            isActive = true
        ),
        HeroSlide(
            id = "slide-3",
            title = "এনায়েতপুর শরীফ",
            subtitle = "শান্ত আধ্যাত্মিক পরিবেশ ও দৃষ্টিনন্দন মসজিদ কমপ্লেক্স",
            localDrawableKey = "enayetpur_sharif",
            sortOrder = 2,
            isActive = true
        ),
        HeroSlide(
            id = "slide-4",
            title = "সিরাজগঞ্জের ঐতিহ্যবাহী তাঁতশিল্প",
            subtitle = "বেলকুচি ও শাহজাদপুরের কারিগরদের বোনা খাঁটি শাড়ি ও গামছা",
            localDrawableKey = "sirajganj_handloom",
            sortOrder = 3,
            isActive = true
        )
    )

    val sportsEvents: List<SportsEvent> = listOf(
        SportsEvent(
            id = "sp-1",
            title = "সিরাজগঞ্জ গোল্ডকাপ ফুটবল টুর্নামেন্ট — ফাইনাল",
            sportType = SportType.FOOTBALL,
            status = MatchStatus.LIVE,
            teamA = "সদর একাদশ",
            teamB = "শাহজাদপুর স্পোর্টিং ক্লাব",
            venue = "শহীদ শামসুদ্দিন স্টেডিয়াম",
            upazila = "সিরাজগঞ্জ সদর",
            matchDateTime = "আজ, বিকাল ৩:৩০",
            scoreOrResult = "সদর ২ – ১ শাহজাদপুর (৭২ মিনিট)",
            localDrawableKey = "jamuna_hardpoint",
            organizerUserId = "admin",
            isVerified = true
        ),
        SportsEvent(
            id = "sp-2",
            title = "উল্লাপাড়া প্রিমিয়ার টি-২০ ক্রিকেট কাপ",
            sportType = SportType.CRICKET,
            status = MatchStatus.UPCOMING,
            teamA = "উল্লাপাড়া টাইগার্স",
            teamB = "বেলকুচি ওয়ারিয়র্স",
            venue = "সরকারি আকবর আলী কলেজ মাঠ",
            upazila = "উল্লাপাড়া",
            matchDateTime = "৩১ ডিসেম্বর ২০২৬, সকাল ৯:৩০",
            scoreOrResult = "",
            organizerUserId = "org-2",
            isVerified = true
        ),
        SportsEvent(
            id = "sp-3",
            title = "শীতকালীন ব্যাডমিন্টন নাইট টুর্নামেন্ট",
            sportType = SportType.BADMINTON,
            status = MatchStatus.UPCOMING,
            teamA = "কামারখন্দ স্ম্যাশার্স",
            teamB = "রায়গঞ্জ শাটলার্স",
            venue = "জামতৈল যুব সংঘ কোর্ট",
            upazila = "কামারখন্দ",
            matchDateTime = "০২ জানুয়ারি ২০২৭, সন্ধ্যা ৭:০০",
            scoreOrResult = "",
            organizerUserId = "org-3",
            isVerified = false
        ),
        SportsEvent(
            id = "sp-4",
            title = "তাড়াশ আন্তঃইউনিয়ন ভলিবল চ্যাম্পিয়নশিপ",
            sportType = SportType.VOLLEYBALL,
            status = MatchStatus.FINISHED,
            teamA = "তাড়াশ সদর দল",
            teamB = "বারুহাস একাদশ",
            venue = "তাড়াশ কেন্দ্রীয় খেলার মাঠ",
            upazila = "তাড়াশ",
            matchDateTime = "২৭ ডিসেম্বর ২০২৬, বিকাল ৪:০০",
            scoreOrResult = "তাড়াশ সদর ৩ – ১ বারুহাস (জয়ী: তাড়াশ সদর)",
            organizerUserId = "org-4",
            isVerified = true
        ),
        SportsEvent(
            id = "sp-5",
            title = "চৌহালী চরাঞ্চল কাবাডি প্রতিযোগিতা",
            sportType = SportType.OTHER,
            status = MatchStatus.FINISHED,
            teamA = "খাসকাউলিয়া যুব দল",
            teamB = "বাঘুটিয়া স্পোর্টস ক্লাব",
            venue = "চৌহালী উপজেলা পরিষদ মাঠ",
            upazila = "চৌহালী",
            matchDateTime = "২৫ ডিসেম্বর ২০২৬, বিকাল ৩:০০",
            scoreOrResult = "খাসকাউলিয়া ৩৪ – ২৮ বাঘুটিয়া",
            organizerUserId = "org-5",
            isVerified = false
        )
    )
}
