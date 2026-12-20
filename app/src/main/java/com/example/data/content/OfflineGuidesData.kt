package com.example.data.content

import com.example.model.CvTemplate
import com.example.model.DictEntry
import com.example.model.EduBook
import com.example.model.FarmingGuide

object OfflineGuidesData {

    val farmingGuides: List<FarmingGuide> = listOf(
        FarmingGuide(
            id = "wheat",
            cropName = "Wheat (Gandum)",
            urduName = "گندم",
            season = "Rabi (Winter)",
            soilType = "Well-drained loamy / clay-loam soil, pH 6.5–7.8",
            sowingWindow = "Punjab & Sindh: 1–20 November ( Sindh southern belt can start late Oct ). Seed rate: 45–50 kg/acre for timely sowing, 55–60 kg/acre for late sowing.",
            irrigationPlan = "4–5 critical irrigations: 1st at crown root (21–25 days), 2nd at tillering, 3rd at booting/heading, 4th at grain filling. Avoid waterlogging.",
            fertilizerPlan = "Balanced baseline: 1 bag DAP + 0.5 bag SOP/MOP at sowing, then 2 bags Urea split between 1st and 2nd irrigation (adjust via soil test).",
            pestControl = "Scout for yellow/leaf rust in cool humid Feb weather, aphids at earing stage, and narrow/broadleaf weeds early (30–40 days post sowing). Use approved agriculture department sprays only.",
            harvestTips = "Harvest when grain moisture drops near 12–14% and straw turns golden brittle. Store in clean dry bags with ventilation.",
        ),
        FarmingGuide(
            id = "rice",
            cropName = "Rice (Chawal / Basmati)",
            urduName = "چاول / باسمتی",
            season = "Kharif (Summer)",
            soilType = "Heavy clay / clay-loam that retains standing water",
            sowingWindow = "Nursery sowing: May–June (Basmati late May–June). Transplanting: 25–30 days old seedlings, 9×9 inch spacing (~80,000 hills/acre).",
            irrigationPlan = "Keep 2–3 inches standing water during early establishment, then alternate wetting & drying to save water and strengthen roots. Drain 10–14 days before harvest.",
            fertilizerPlan = "DAP + Zinc Sulphate (33%) at puddling/transplanting; split Urea in 2–3 doses at 20, 40, and 55 days after transplanting.",
            pestControl = "Watch for stem borer, leaf folder, bacterial leaf blight, and blast. Maintain field sanitation and rotate varieties.",
            harvestTips = "Harvest when 80–85% of panicles turn straw-colored. Sun-dry paddy slowly to reduce broken grains during milling.",
        ),
        FarmingGuide(
            id = "cotton",
            cropName = "Cotton (Kapas)",
            urduName = "کپاس",
            season = "Kharif (Summer)",
            soilType = "Deep sandy-loam to clay-loam with good drainage",
            sowingWindow = "Sindh: March–May. Punjab: April–May using certified Bt / tolerant seed varieties. Delinted seed rate: 6–8 kg/acre.",
            irrigationPlan = "First light irrigation 30–35 days after sowing (rauni before sowing), then every 12–15 days depending on heat. Cut off water once bolls start opening.",
            fertilizerPlan = "Basal Phosphorus + Potash at sowing; apply Nitrogen (Urea) in 3 splits: 1st irrigation, squaring, and early boll formation.",
            pestControl = "Monitor whitefly, jassid, thrips, and pink bollworm twice weekly using pheromone traps and scouting thresholds. Protect beneficial insects.",
            harvestTips = "Pick clean dry cotton after morning dew dries. Keep first, second, and late pickings separate for better mandi grade and price.",
        ),
        FarmingGuide(
            id = "sugarcane",
            cropName = "Sugarcane (Ganna)",
            urduName = "گنا",
            season = "Annual (Sept & Feb-Mar)",
            soilType = "Deep fertile silt-loam with reliable irrigation",
            sowingWindow = "Autumn crop: September (higher yield). Spring crop: February–March. Use 2–3 budded healthy setts from disease-free plots in 4-ft trenches.",
            irrigationPlan = "Needs 16–20 irrigations yearly: frequent (7–10 days) in May–July heat, 15–20 days in winter. Trench planting saves ~30% water.",
            fertilizerPlan = "Apply well-rotted FYM during land prep plus balanced NPK; earth up trenches at 90–100 days to prevent lodging.",
            pestControl = "Treat setts against red rot and smut before planting. Monitor top/stem borers and pyrilla; prefer biological control (Trichogramma cards).",
            harvestTips = "Harvest at peak sugar recovery (Nov–Mar). Crush within 24–36 hours after cutting to avoid weight and sucrose loss.",
        ),
        FarmingGuide(
            id = "maize",
            cropName = "Maize (Makai)",
            urduName = "مکئی",
            season = "Spring & Autumn",
            soilType = "Well-drained loamy soil; sensitive to standing water",
            sowingWindow = "Spring: late Jan–Feb. Autumn: mid-July–August. Ridge planting with 8–10 kg hybrid seed per acre.",
            irrigationPlan = "Never let maize wilt during tasseling, silking, and grain-filling stages. Excess water in young crop stunts growth.",
            fertilizerPlan = "Higher nitrogen feeder: apply basal P & K + Zinc, then split Urea across 3–4 weeks intervals up to pre-tasseling.",
            pestControl = "Early scouting for fall armyworm and shoot fly is essential—inspect the central whorl weekly after emergence.",
            harvestTips = "Harvest cobs when husk turns dry brown and a black layer forms at kernel base. Dry kernels below 13% moisture before storage.",
        ),
        FarmingGuide(
            id = "mango_citrus",
            cropName = "Mango & Citrus Orchards",
            urduName = "آم اور کنو / مالٹا",
            season = "Perennial Orchard",
            soilType = "Deep loamy soil without hardpan; low salinity preferred",
            sowingWindow = "New saplings: Feb–Mar or Aug–Sep. Keep proper spacing (Mango 30–35 ft, Citrus 20–22 ft) for sunlight and airflow.",
            irrigationPlan = "Young trees need light weekly water in summer. Mature trees benefit from drip/ring basins; reduce irrigation before flowering induction.",
            fertilizerPlan = "Apply organic FYM + balanced NPK in split doses after harvest and before flowering. Micronutrients (Zn, B) prevent fruit drop.",
            pestControl = "Control fruit fly with traps & sanitation (collect fallen fruit). Spray copper/sulphur preventively for anthracnose, powdery mildew, and citrus canker.",
            harvestTips = "Harvest with clippers leaving a short stem to avoid sap burn and bruising. Grade fruits carefully before packing.",
        ),
    )

    val educationBooks: List<EduBook> = listOf(
        EduBook(
            id = "math_essentials",
            title = "Essential Mathematics Handbook",
            urduTitle = "ریاضی کی بنیادی کتاب",
            subject = "Mathematics",
            level = "Matric / FSc / Entry Test",
            sections = listOf(
                "Algebra Formulas" to "• (a + b)² = a² + 2ab + b²\n• (a − b)² = a² − 2ab + b²\n• a² − b² = (a − b)(a + b)\n• Quadratic Formula: x = (−b ± √(b² − 4ac)) / 2a",
                "Percentage & Profit/Loss" to "• Percentage = (Part ÷ Total) × 100\n• Profit = Selling Price − Cost Price\n• Profit % = (Profit ÷ Cost Price) × 100\n• Discount Price = Original × (1 − Discount%/100)",
                "Geometry Areas" to "• Rectangle: L × W   |   Square: s²\n• Triangle: ½ × base × height\n• Circle: Area = πr², Circumference = 2πr\n• 1 Marla (Standard Lahore) = 272.25 sq ft (225 sq ft in some urban housing societies). 1 Kanal = 20 Marlas. 1 Acre = 8 Kanals.",
                "Trigonometry Core" to "• sin(θ) = Opposite / Hypotenuse\n• cos(θ) = Adjacent / Hypotenuse\n• tan(θ) = Opposite / Adjacent\n• sin²θ + cos²θ = 1\n• Values: sin 0°=0, 30°=0.5, 45°≈0.707, 60°≈0.866, 90°=1",
            ),
        ),
        EduBook(
            id = "physics_science",
            title = "Everyday Science & Physics Notes",
            urduTitle = "سائنس اور فزکس نوٹس",
            subject = "Science & Physics",
            level = "Grades 8–12",
            sections = listOf(
                "Newton's Three Laws" to "1. Inertia: An object stays at rest or constant motion unless acted on by a net force.\n2. F = m × a (Force equals mass times acceleration).\n3. Action–Reaction: Every action has an equal and opposite reaction.",
                "Motion Equations" to "• v = u + at\n• s = ut + ½at²\n• v² = u² + 2as\n(u = initial velocity, v = final velocity, a = acceleration, t = time, s = distance)",
                "Electricity & Power" to "• Ohm's Law: V = I × R (Voltage = Current × Resistance)\n• Electrical Power: P = V × I (Watts)\n• Energy Unit (kWh): (Watts × Hours) ÷ 1000\nExample: A 100W fan running 10 hours uses 1 unit (kWh).",
                "Biology Quick Facts" to "• Cell is the basic unit of life.\n• Mitochondria generate energy (ATP).\n• Photosynthesis: CO₂ + H₂O + Sunlight → Glucose + O₂.",
            ),
        ),
        EduBook(
            id = "english_grammar",
            title = "English Grammar & Tenses Guide",
            urduTitle = "انگلش گرامر گائیڈ",
            subject = "English",
            level = "Beginner to Advanced",
            sections = listOf(
                "Present Tenses" to "• Indefinite: Subject + V1(s/es) → She reads books.\n• Continuous: is/am/are + V-ing → They are studying.\n• Perfect: has/have + V3 → He has finished work.\n• Perfect Continuous: has/have been + V-ing + since/for.",
                "Past Tenses" to "• Indefinite: Subject + V2 → We visited Lahore.\n• Continuous: was/were + V-ing → It was raining.\n• Perfect: had + V3 → The train had left.\n• Use 'did + V1' for negative/question in Past Simple.",
                "Future Tenses" to "• Indefinite: will/shall + V1 → I will call you.\n• Continuous: will be + V-ing → She will be traveling.\n• Perfect: will have + V3 → We will have arrived by 8 PM.",
                "Active vs Passive Voice" to "• Active: Ali wrote the letter.\n• Passive: The letter was written by Ali.\nAlways keep the tense consistent and use the 3rd verb form (V3) in passive voice.",
            ),
        ),
        EduBook(
            id = "pakistan_studies",
            title = "Pakistan Studies Quick Reference",
            urduTitle = "مطالعہ پاکستان",
            subject = "Pakistan Studies",
            level = "Matric / CSS / Jobs",
            sections = listOf(
                "Key Historical Dates" to "• 1906: Formation of All-India Muslim League (Dhaka).\n• 1930: Allama Iqbal's Allahabad Address.\n• 23 Mar 1940: Lahore Resolution (Pakistan Resolution).\n• 14 Aug 1947: Independence of Pakistan.\n• 1956, 1962, 1973: Constitutions of Pakistan (1973 active).",
                "Geography & Rivers" to "• Highest peak: K2 (8,611 m, Karakoram Range).\n• Major rivers: Indus (Sindh), Jhelum, Chenab, Ravi, Sutlej.\n• Provinces: Punjab, Sindh, Khyber Pakhtunkhwa, Balochistan + GB & AJK.",
                "National Symbols" to "• Founder: Quaid-e-Azam Muhammad Ali Jinnah.\n• National Poet: Allama Muhammad Iqbal.\n• National Language: Urdu. Animal: Markhor. Bird: Chukar. Tree: Deodar. Flower: Jasmine.",
            ),
        ),
        EduBook(
            id = "computer_basics",
            title = "Computer & Digital Literacy",
            urduTitle = "کمپیوٹر اور ڈیجیٹل تعلیم",
            subject = "Computer Science",
            level = "Students & Office Work",
            sections = listOf(
                "Hardware vs Software" to "• CPU: Brain of the computer (executes instructions).\n• RAM: Fast temporary memory (lost when powered off).\n• Storage (SSD/HDD): Permanent storage for files & apps.\n• OS: Android, Windows, Linux manage hardware and apps.",
                "Essential Shortcuts" to "• Ctrl+C / Ctrl+V: Copy / Paste\n• Ctrl+X: Cut   |   Ctrl+Z: Undo\n• Ctrl+S: Save  |   Ctrl+F: Find\n• Ctrl+A: Select All   |   Ctrl+P: Print",
                "Cyber Safety Rules" to "• Never share OTP codes, CNIC photos, or banking PINs.\n• Verify links before entering passwords.\n• Keep offline backups of important PDFs and notes.",
            ),
        ),
        EduBook(
            id = "islamiyat_basics",
            title = "Islamiyat Core Knowledge",
            urduTitle = "اسلامیات بنیادی معلومات",
            subject = "Islamiyat",
            level = "General Reference",
            sections = listOf(
                "Five Pillars of Islam" to "1. Shahadah (Declaration of Faith)\n2. Salah (Five Daily Prayers)\n3. Zakat (Obligatory Charity — 2.5% annually on Nisab)\n4. Sawm (Fasting in Ramadan)\n5. Hajj (Pilgrimage to Makkah once if able)",
                "Articles of Faith (Iman-e-Mufassal)" to "Belief in: Allah, His Angels, His Revealed Books, His Messengers, the Day of Judgment, Divine Decree (Qadar), and Resurrection after death.",
                "Daily Duas (Arabic & Meaning)" to "• Before eating: بِسْمِ اللَّهِ (In the name of Allah)\n• After eating: الْحَمْدُ لِلَّهِ (All praise is for Allah)\n• Seeking knowledge: رَبِّ زِدْنِي عِلْمًا (My Lord, increase me in knowledge)",
            ),
        ),
    )

    val cvTemplates: List<CvTemplate> = listOf(
        CvTemplate(
            id = "job_cv",
            title = "Professional Job CV",
            category = "CV / Resume",
            fields = listOf("Full Name", "City", "Phone", "Email", "Target Role", "Education", "Experience", "Skills"),
            bodyTemplate = """
                {Full Name}
                {City} | Phone: {Phone} | Email: {Email}

                CAREER OBJECTIVE
                Motivated and dependable candidate seeking the role of {Target Role} where I can contribute strong work ethic, communication, and practical problem-solving skills.

                EDUCATION
                {Education}

                EXPERIENCE
                {Experience}

                KEY SKILLS
                {Skills}

                LANGUAGES
                Urdu, English

                REFERENCES
                Available upon request.
            """.trimIndent(),
        ),
        CvTemplate(
            id = "leave_application",
            title = "School / College / Office Leave",
            category = "Application",
            fields = listOf("Recipient", "Organization", "Applicant Name", "Role/Class", "Reason", "From Date", "To Date"),
            bodyTemplate = """
                To,
                The {Recipient},
                {Organization}.

                Subject: Application for Leave

                Respected Sir/Madam,

                With due respect, I, {Applicant Name} ({Role/Class}), humbly request leave from {From Date} to {To Date} due to {Reason}. I will complete any pending work/assignments promptly upon my return.

                I shall be very grateful for your kind approval.

                Yours obediently,
                {Applicant Name}
            """.trimIndent(),
        ),
        CvTemplate(
            id = "bank_request",
            title = "Bank Account / Cheque Book Request",
            category = "Formal Letter",
            fields = listOf("Branch Name", "Account Title", "Account Number", "CNIC", "Request Detail", "Phone"),
            bodyTemplate = """
                To,
                The Branch Manager,
                {Branch Name}.

                Subject: Request for {Request Detail}

                Dear Sir/Madam,

                I hold an account at your branch under the following details:
                Account Title: {Account Title}
                Account Number: {Account Number}
                CNIC: {CNIC}

                I kindly request you to process my request for {Request Detail} at your earliest convenience. Please contact me on {Phone} if any verification is needed.

                Thank you for your cooperation.

                Sincerely,
                {Account Title}
            """.trimIndent(),
        ),
        CvTemplate(
            id = "complaint_letter",
            title = "Utility / Civic Complaint Letter",
            category = "Formal Letter",
            fields = listOf("Department", "Area/City", "Applicant Name", "Reference No", "Issue Description", "Phone"),
            bodyTemplate = """
                To,
                The Officer In-Charge,
                {Department}, {Area/City}.

                Subject: Complaint Regarding {Issue Description}

                Respected Sir/Madam,

                I am writing to draw your urgent attention to the issue of {Issue Description} in our area (Ref No: {Reference No}). This problem is causing serious inconvenience to local residents and needs prompt resolution.

                Kindly inspect and resolve the matter as soon as possible. You may reach me at {Phone}.

                Thank you,
                {Applicant Name}
            """.trimIndent(),
        ),
        CvTemplate(
            id = "experience_letter",
            title = "Experience Certificate Request",
            category = "Office Letter",
            fields = listOf("HR Manager", "Company Name", "Employee Name", "Designation", "Dates Worked", "Phone"),
            bodyTemplate = """
                To,
                {HR Manager},
                {Company Name}.

                Subject: Request for Experience Certificate

                Dear Sir/Madam,

                I worked with {Company Name} as {Designation} from {Dates Worked}. I kindly request an official experience certificate confirming my tenure and duties for my records.

                Please let me know when I may collect it (Contact: {Phone}).

                Regards,
                {Employee Name}
            """.trimIndent(),
        ),
    )

    val dictionaryEntries: List<DictEntry> = listOf(
        DictEntry("Knowledge", "علم", "Ilm", "Education", "Knowledge is the key to progress."),
        DictEntry("Education", "تعلیم", "Taleem", "Education", "Education builds a strong nation."),
        DictEntry("Book", "کتاب", "Kitab", "Education", "Open your book to page ten."),
        DictEntry("Teacher", "استاد", "Ustad", "Education", "Respect your teacher always."),
        DictEntry("Student", "طالب علم", "Talib-e-ilm", "Education", "Every student should ask questions."),
        DictEntry("Question", "سوال", "Sawal", "Education", "That is a very good question."),
        DictEntry("Answer", "جواب", "Jawab", "Education", "Write the correct answer clearly."),
        DictEntry("School", "اسکول", "School", "Education", "She walks to school every morning."),
        DictEntry("Exam", "امتحان", "Imtehan", "Education", "Prepare early for the exam."),
        DictEntry("Result", "نتیجہ", "Nateja", "Education", "The exam result will arrive soon."),
        DictEntry("Science", "سائنس", "Science", "Education", "Science explains natural laws."),
        DictEntry("Mathematics", "ریاضی", "Riyazi", "Education", "Practice mathematics daily."),
        DictEntry("History", "تاریخ", "Tareekh", "Education", "We learn wisdom from history."),
        DictEntry("Language", "زبان", "Zaban", "Education", "Urdu is our national language."),
        DictEntry("Dictionary", "لغت", "Lughat", "Education", "Check the spelling in a dictionary."),
        DictEntry("Peace", "امن", "Amn", "Daily", "We all pray for lasting peace."),
        DictEntry("Friend", "دوست", "Dost", "Daily", "A true friend helps in need."),
        DictEntry("Companion", "ساتھی", "Saathi", "Daily", "Pakistan AI Saathi is your companion."),
        DictEntry("Family", "خاندان", "Khandan", "Daily", "Spend quality time with family."),
        DictEntry("Home", "گھر", "Ghar", "Daily", "There is comfort at home."),
        DictEntry("Water", "پانی", "Pani", "Daily", "Save clean drinking water."),
        DictEntry("Bread", "روٹی", "Roti", "Daily", "Fresh bread tastes delicious."),
        DictEntry("Time", "وقت", "Waqt", "Daily", "Value every moment of time."),
        DictEntry("Work", "کام", "Kaam", "Daily", "Hard work brings honest success."),
        DictEntry("Rest", "آرام", "Aaram", "Daily", "Take proper rest after work."),
        DictEntry("Morning", "صبح", "Subah", "Daily", "Wake up early in the morning."),
        DictEntry("Evening", "شام", "Shaam", "Daily", "Meet me in the evening."),
        DictEntry("Night", "رات", "Raat", "Daily", "The sky is clear at night."),
        DictEntry("Today", "آج", "Aaj", "Daily", "Start your goal today."),
        DictEntry("Tomorrow", "کل", "Kal", "Daily", "Plan well for tomorrow."),
        DictEntry("Patience", "صبر", "Sabr", "Values", "Patience brings calm strength."),
        DictEntry("Gratitude", "شکر", "Shukr", "Values", "Live with gratitude each day."),
        DictEntry("Truth", "سچ", "Sach", "Values", "Always speak the truth."),
        DictEntry("Honesty", "ایمانداری", "Imandari", "Values", "Honesty earns lasting trust."),
        DictEntry("Respect", "عزت / احترام", "Izzat", "Values", "Treat elders with respect."),
        DictEntry("Hope", "امید", "Umeed", "Values", "Keep hope alive in hard times."),
        DictEntry("Courage", "حوصلہ", "Hausla", "Values", "Face challenges with courage."),
        DictEntry("Mercy", "رحم", "Rehm", "Values", "Show mercy to all creatures."),
        DictEntry("Justice", "انصاف", "Insaaf", "Values", "Justice sustains every society."),
        DictEntry("Help", "مدد", "Madad", "Values", "Help your neighbors kindly."),
        DictEntry("Forgiveness", "معافی", "Maafi", "Values", "Ask forgiveness with sincerity."),
        DictEntry("Unity", "اتحاد", "Ittehad", "Values", "Unity makes us resilient."),
        DictEntry("Faith", "ایمان", "Iman", "Values", "Strength grows from steady faith."),
        DictEntry("Discipline", "نظم و ضبط", "Nazm-o-Zabt", "Values", "Discipline shapes daily habits."),
        DictEntry("Business", "کاروبار", "Karobar", "Business", "Record every business expense."),
        DictEntry("Profit", "منافع", "Munafa", "Business", "Calculate net profit monthly."),
        DictEntry("Loss", "نقصان", "Nuqsan", "Business", "Careful budgeting prevents loss."),
        DictEntry("Price", "قیمت", "Qeemat", "Business", "Ask for the total price first."),
        DictEntry("Discount", "رعایت", "Riayat", "Business", "The shop offers a 10% discount."),
        DictEntry("Money", "پیسہ / رقم", "Paisa / Raqam", "Business", "Save a portion of your money."),
        DictEntry("Income", "آمدنی", "Aamadni", "Business", "Track your monthly income."),
        DictEntry("Expense", "خرچہ", "Kharcha", "Business", "Reduce unnecessary expenses."),
        DictEntry("Debt", "قرض", "Qarz", "Business", "Repay your debt on schedule."),
        DictEntry("Account", "کھاتہ / حساب", "Khata / Hisab", "Business", "Keep the account ledger updated."),
        DictEntry("Receipt", "رسید", "Raseed", "Business", "Always keep the payment receipt."),
        DictEntry("Salary", "تنخواہ", "Tankhwah", "Business", "Salary is paid on the 1st."),
        DictEntry("Customer", "گاہک", "Gahak", "Business", "Greet every customer politely."),
        DictEntry("Market", "بازار / منڈی", "Bazaar / Mandi", "Business", "Check mandi rates before selling."),
        DictEntry("Agreement", "معاہدہ", "Muahida", "Business", "Read the written agreement carefully."),
        DictEntry("Investment", "سرمایہ کاری", "Sarmayakari", "Business", "Research before any investment."),
        DictEntry("Wheat", "گندم", "Gandum", "Farming", "Wheat is sown in November."),
        DictEntry("Rice", "چاول", "Chawal", "Farming", "Basmati rice needs clean water."),
        DictEntry("Cotton", "کپاس", "Kapas", "Farming", "Cotton thrives in warm summers."),
        DictEntry("Sugarcane", "گنا", "Ganna", "Farming", "Fresh sugarcane yields more juice."),
        DictEntry("Soil", "مٹی", "Mitti", "Farming", "Test the soil before planting."),
        DictEntry("Seed", "بیج", "Beej", "Farming", "Use certified healthy seeds."),
        DictEntry("Harvest", "فصل کی کٹائی", "Katai", "Farming", "The harvest looks strong this year."),
        DictEntry("Fertilizer", "کھاد", "Khaad", "Farming", "Apply balanced fertilizer properly."),
        DictEntry("Irrigation", "آبپاشی", "Aabpashi", "Farming", "Drip irrigation saves water."),
        DictEntry("Crop", "فصل", "Fasal", "Farming", "Protect your crop from pests."),
        DictEntry("Farmer", "کسان", "Kisan", "Farming", "The farmer feeds the country."),
        DictEntry("Rain", "بارش", "Barish", "Farming", "Light rain cooled the weather."),
        DictEntry("Weather", "موسم", "Mausam", "Farming", "Check the weather forecast."),
        DictEntry("Health", "صحت", "Sehat", "Health", "Health is our greatest blessing."),
        DictEntry("Medicine", "دوائی", "Dawai", "Health", "Take medicine as advised."),
        DictEntry("Doctor", "ڈاکٹر / طبیب", "Doctor", "Health", "Consult a doctor for fever."),
        DictEntry("Hospital", "ہسپتال", "Aspatal", "Health", "The hospital is open all day."),
        DictEntry("Cleanliness", "صفائی", "Safai", "Health", "Cleanliness prevents illness."),
        DictEntry("Exercise", "ورزش", "Warzish", "Health", "Walk daily for light exercise."),
        DictEntry("Sleep", "نیند", "Neend", "Health", "Adults need seven hours of sleep."),
        DictEntry("Food", "خوراک", "Khuraak", "Health", "Eat fresh and balanced food."),
        DictEntry("Computer", "کمپیوٹر", "Computer", "Tech", "Back up files on your computer."),
        DictEntry("Internet", "انٹرنیٹ", "Internet", "Tech", "Offline tools work without internet."),
        DictEntry("Storage", "سٹوریج / ذخیرہ", "Storage", "Tech", "Free storage before downloading models."),
        DictEntry("Password", "خفیہ کوڈ", "Password", "Tech", "Never share your password."),
        DictEntry("Battery", "بیٹری", "Battery", "Tech", "Charge the battery before travel."),
        DictEntry("Message", "پیغام", "Paigham", "Tech", "Send a clear short message."),
        DictEntry("File", "فائل", "File", "Tech", "Import a PDF file into Library."),
        DictEntry("Download", "ڈاؤن لوڈ", "Download", "Tech", "Download books for offline study."),
        DictEntry("Update", "اپ ڈیٹ / تجدید", "Update", "Tech", "Update packages when on Wi-Fi."),
        DictEntry("Privacy", "رازداری", "Razdari", "Tech", "Local notes keep privacy intact."),
        DictEntry("Road", "سڑک", "Sarak", "Travel", "Drive safely on the road."),
        DictEntry("Journey", "سفر", "Safar", "Travel", "Have a safe journey home."),
        DictEntry("Ticket", "ٹکٹ", "Ticket", "Travel", "Book the train ticket early."),
        DictEntry("City", "شہر", "Shehr", "Travel", "Lahore is a historic city."),
        DictEntry("Village", "گاؤں", "Gaon", "Travel", "Life in the village feels calm."),
        DictEntry("Mountain", "پہاڑ", "Pahar", "Travel", "K2 is the highest mountain here."),
        DictEntry("River", "دریا", "Darya", "Travel", "The Indus river flows south."),
        DictEntry("Bridge", "پل", "Pul", "Travel", "Cross the bridge carefully."),
        DictEntry("Direction", "سمت", "Simt", "Travel", "Check the compass direction."),
        DictEntry("Safety", "حفاظت", "Hifazat", "Travel", "Wear a helmet for safety."),
    )
}
