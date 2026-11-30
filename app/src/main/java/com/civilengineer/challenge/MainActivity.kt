package com.civilengineer.challenge

import android.app.Activity
import android.os.Bundle
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

data class Question(val subject: String, val text: String, val choices: List<String>, val answer: Int, val explanation: String)

class MainActivity : Activity() {
    private val bg = Color.rgb(245, 247, 246)
    private val green = Color.rgb(23, 107, 91)
    private val dark = Color.rgb(28, 39, 37)
    private lateinit var root: LinearLayout
    private var playerName = "مهندس"
    private var roomCode = ""
    private var score = 0
    private var index = 0
    private var currentQuestions = listOf<Question>()
    private var roomRef: DatabaseReference? = null
    private var uid: String = ""

    private val questions = listOf(
        Question("خرسانة", "ما الوظيفة الأساسية لحديد التسليح في الكمرة الخرسانية؟",
            listOf("مقاومة الشد", "تقليل وزن الكمرة", "زيادة الهبوط", "منع الزحف تماماً"), 0,
            "الخرسانة قوية في الضغط وضعيفة في الشد؛ لذلك يوضع الحديد لمقاومة قوى الشد."),
        Question("خرسانة", "أي اختبار يُستخدم لقياس قابلية تشغيل الخرسانة الطازجة؟",
            listOf("اختبار الهبوط Slump", "اختبار المكعب", "اختبار الشد", "اختبار القلب الخرساني"), 0,
            "اختبار الهبوط يعطي مؤشراً على قوام وقابلية تشغيل الخرسانة الطازجة."),
        Question("خرسانة", "ماذا تعني مقاومة C30 غالباً؟",
            listOf("مقاومة ضغط مميزة 30 MPa", "وزن المتر المكعب 30 طن", "هبوط 30 سم", "نسبة أسمنت 30%"), 0,
            "الرقم يشير إلى مقاومة الضغط المميزة وفق نظام تصنيف الخرسانة المستخدم."),
        Question("تحليل إنشائي", "في كمرة بسيطة الارتكاز تحت حمل موزع منتظم، أين يكون العزم الموجب الأكبر؟",
            listOf("منتصف البحر", "عند الركيزة", "خارج البحر", "يساوي صفراً بكل البحر"), 0,
            "في الحالة المثالية للحمل المنتظم يكون أكبر عزم موجب عند منتصف البحر."),
        Question("تحليل إنشائي", "ما وحدة عزم الانحناء؟",
            listOf("kN.m", "kN/m", "kN", "m²"), 0,
            "العزم = قوة × مسافة، لذلك وحدته قوة مضروبة في طول."),
        Question("تحليل إنشائي", "ما المقصود بدرجة الحرية في المنشأ؟",
            listOf("إزاحة أو دوران مستقل ممكن", "عدد الأدوار", "مقاومة الخرسانة", "طول الكمرة فقط"), 0,
            "درجة الحرية تمثل حركة مستقلة لازمة لوصف إزاحة أو دوران نقطة/عنصر."),
        Question("منشآت معدنية", "ما الاستخدام الأساسي للـ Gusset Plate؟",
            listOf("ربط عناصر الجمالون", "عزل الخرسانة", "قياس الهبوط", "زيادة مقاومة التربة"), 0,
            "لوح الوصلات يجمع ويربط عناصر الجمالون عند العقد."),
        Question("منشآت معدنية", "أي نوع من المسامير يُستخدم عادةً في الوصلات الإنشائية عالية المقاومة؟",
            listOf("High-strength bolts", "مسامير خشب", "مسامير بلاستيك", "دبابيس عادية"), 0,
            "المسامير عالية المقاومة مصممة لنقل القوى في الوصلات الإنشائية."),
        Question("منشآت معدنية", "ما المقصود بـ Buckling؟",
            listOf("انبعاج العنصر تحت الضغط", "صدأ الحديد", "قص الخرسانة", "لحام الوصلة"), 0,
            "الانبعاج فقدان للاستقرار قد يحدث في العناصر المضغوطة."),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            FirebaseApp.initializeApp(this)
            FirebaseAuth.getInstance().signInAnonymously().addOnSuccessListener {
                uid = it.user?.uid ?: ""
            }
        } catch (_: Exception) { }
        showHome()
    }

    private fun setup(title: String) {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(bg)
        }
        val scroller = ScrollView(this)
        scroller.addView(root)
        setContentView(scroller)
        val heading = TextView(this).apply {
            text = title
            textSize = 25f
            setTextColor(dark)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(4, 12, 4, 18)
        }
        root.addView(heading)
    }

    private fun label(text: String, size: Float = 17f) {
        root.addView(TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(dark)
            setPadding(4, 10, 4, 10)
        })
    }

    private fun button(text: String, action: () -> Unit) {
        val b = Button(this).apply {
            this.text = text
            isAllCaps = false
            textSize = 16f
            setTextColor(Color.WHITE)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(green))
            setOnClickListener { action() }
        }
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.setMargins(0, 8, 0, 8)
        root.addView(b, lp)
    }

    private fun showHome() {
        setup("Civil Engineer Challenge")
        label("اتعلم، اختبر نفسك، واتحدى أصحابك 👷", 18f)
        label("المواد: الخرسانة • التحليل الإنشائي • المنشآت المعدنية")
        val nameInput = EditText(this).apply {
            hint = "اكتب اسم اللاعب"
            setText(playerName.takeIf { it != "مهندس" } ?: "")
            textSize = 16f
        }
        root.addView(nameInput)
        button("حفظ الاسم") { playerName = nameInput.text.toString().trim().ifBlank { "مهندس" }; toast("تم حفظ الاسم") }
        button("ابدأ تحدي فردي") {
            playerName = nameInput.text.toString().trim().ifBlank { playerName }
            currentQuestions = questions.shuffled()
            score = 0; index = 0
            showQuestion()
        }
        button("إنشاء غرفة أونلاين") {
            playerName = nameInput.text.toString().trim().ifBlank { playerName }
            createRoom()
        }
        val codeInput = EditText(this).apply { hint = "اكتب كود الغرفة"; textSize = 16f }
        root.addView(codeInput)
        button("انضم لغرفة") {
            playerName = nameInput.text.toString().trim().ifBlank { playerName }
            joinRoom(codeInput.text.toString().trim().uppercase())
        }
        label("الإصدار الأول: أسئلة تجريبية، والغرف الأونلاين تحتاج ربط Firebase الخاص بصاحب التطبيق.", 13f)
    }

    private fun showQuestion() {
        if (index >= currentQuestions.size) {
            setup("انتهى التحدي")
            label("نتيجتك: $score من ${currentQuestions.size * 10}", 22f)
            label("عدد الإجابات الصحيحة: ${score / 10}")
            button("العودة للرئيسية") { showHome() }
            return
        }
        val q = currentQuestions[index]
        setup("${q.subject} — ${index + 1}/${currentQuestions.size}")
        label(q.text, 20f)
        q.choices.forEachIndexed { i, choice ->
            button(choice) {
                val correct = i == q.answer
                if (correct) score += 10
                showFeedback(correct, q.explanation)
            }
        }
        label("النقاط: $score", 15f)
    }

    private fun showFeedback(correct: Boolean, explanation: String) {
        setup(if (correct) "إجابة صحيحة ✅" else "إجابة غير صحيحة")
        label(explanation)
        button("السؤال التالي") { index++; showQuestion() }
    }

    private fun createRoom() {
        val db = getDatabaseOrNull()
        if (db == null || uid.isBlank()) {
            toast("اربط Firebase أولاً من ملف الإعدادات ثم أعد تشغيل التطبيق")
            return
        }
        roomCode = (100000..999999).random().toString()
        roomRef = db.getReference("rooms").child(roomCode)
        val data = mapOf("host" to uid, "status" to "waiting", "createdAt" to ServerValue.TIMESTAMP)
        roomRef!!.setValue(data).addOnSuccessListener {
            roomRef!!.child("players").child(uid).setValue(mapOf("name" to playerName, "score" to 0))
            showRoom(true)
        }.addOnFailureListener { toast("تعذر إنشاء الغرفة: ${it.message}") }
    }

    private fun joinRoom(code: String) {
        val db = getDatabaseOrNull()
        if (db == null || uid.isBlank()) {
            toast("اربط Firebase أولاً من ملف الإعدادات ثم أعد تشغيل التطبيق")
            return
        }
        if (code.length != 6) { toast("كود الغرفة لازم يكون 6 أرقام"); return }
        roomCode = code
        roomRef = db.getReference("rooms").child(code)
        roomRef!!.get().addOnSuccessListener { snap ->
            if (!snap.exists()) { toast("الغرفة غير موجودة"); return@addOnSuccessListener }
            roomRef!!.child("players").child(uid).setValue(mapOf("name" to playerName, "score" to 0))
            showRoom(false)
        }.addOnFailureListener { toast("تعذر الانضمام: ${it.message}") }
    }

    private fun showRoom(isHost: Boolean) {
        setup("غرفة التحدي")
        label("كود الغرفة: $roomCode", 25f)
        label("ابعت الكود لأصحابك عشان ينضموا.")
        label(if (isHost) "أنت منشئ الغرفة" else "أنت انضممت للغرفة")
        val players = TextView(this).apply { textSize = 16f; setTextColor(dark); text = "اللاعبون المتصلون:" }
        root.addView(players)
        roomRef?.child("players")?.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lines = snapshot.children.mapNotNull { it.child("name").getValue(String::class.java) }
                players.text = "اللاعبون (${lines.size}):\n" + lines.joinToString("\n")
            }
            override fun onCancelled(error: DatabaseError) { players.text = error.message }
        })
        if (isHost) button("ابدأ تحدي فردي الآن") {
            roomRef?.child("status")?.setValue("started")
            currentQuestions = questions.shuffled(); score = 0; index = 0; showQuestion()
        }
        button("نسخ كود الغرفة") {
            val cm = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
            cm.setPrimaryClip(android.content.ClipData.newPlainText("Room code", roomCode))
            toast("تم نسخ الكود")
        }
        button("العودة للرئيسية") { showHome() }
    }

    private fun getDatabaseOrNull(): FirebaseDatabase? = try {
        FirebaseDatabase.getInstance()
    } catch (_: Exception) { null }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()
}
