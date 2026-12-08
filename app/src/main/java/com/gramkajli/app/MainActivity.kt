
package com.gramkajli.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.text.InputType
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {

    private val prefs by lazy {
        getSharedPreferences("kajli_data", MODE_PRIVATE)
    }

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()

    private fun text(value: String, size: Float = 17f): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(Color.BLACK)
            setPadding(0, dp(8), 0, dp(8))
        }
    }

    private fun button(value: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = value
            isAllCaps = false
            textSize = 16f
            setOnClickListener { action() }
        }
    }

    private fun field(hintText: String, type: Int = InputType.TYPE_CLASS_TEXT): EditText {
        return EditText(this).apply {
            hint = hintText
            inputType = type
            textSize = 16f
            setSingleLine(true)
        }
    }

    private fun screen(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(20))
            setBackgroundColor(Color.rgb(245, 247, 250))
        }
    }

    private fun addButton(parent: LinearLayout, b: Button) {
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(55)
        )
        params.setMargins(0, dp(5), 0, dp(5))
        parent.addView(b, params)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val test = TextView(this)
    test.text = "ग्रामपंचायत काजळी\nअ‍ॅप सुरू झाले आहे!"
    test.textSize = 24f
    test.setTextColor(Color.BLACK)
    test.gravity = Gravity.CENTER
    test.setBackgroundColor(Color.WHITE)

    setContentView(test)
}

    private fun homeScreen() {
        val root = screen()

        val title = text("ग्रामपंचायत काजळी", 25f)
        title.gravity = Gravity.CENTER
        title.setTextColor(Color.rgb(20, 65, 110))
        root.addView(title)

        val sub = text("कर आकारणी व कर वसुली प्रणाली", 16f)
        sub.gravity = Gravity.CENTER
        root.addView(sub)

        root.addView(text("मुख्य मेनू", 21f))

        val menus = listOf(
            "खातेदार नोंदणी",
            "घरपट्टी",
            "पाणीपट्टी",
            "दिवाबत्ती कर",
            "आरोग्य कर",
            "कर भरणा",
            "वर्षनिहाय थकबाकी",
            "पावती व प्रिंट",
            "वसुली अहवाल",
            "सेटिंग्ज"
        )

        for (item in menus) {
            addButton(root, button(item) {
                if (item == "खातेदार नोंदणी") {
                    registrationScreen()
                } else {
                    Toast.makeText(
                        this,
                        "$item सुविधा पुढील टप्प्यात तयार करू",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
        }

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun registrationScreen() {
        val root = screen()

        root.addView(text("नवीन खातेदार नोंदणी", 23f))

        root.addView(text("ग्रामपंचायतीचा विद्यमान खाते क्रमांक"))
        val account = field("खाते क्रमांक")
        root.addView(account)

        root.addView(text("खातेदाराचे पूर्ण नाव"))
        val name = field("पूर्ण नाव")
        root.addView(name)

        root.addView(text("मोबाईल क्रमांक"))
        val mobile = field(
            "10 अंकी मोबाईल क्रमांक",
            InputType.TYPE_CLASS_PHONE
        )
        root.addView(mobile)

        root.addView(text("संपूर्ण पत्ता"))
        val address = field("गाव, वॉर्ड, घर क्रमांक")
        root.addView(address)

        addButton(root, button("खातेदार सेव्ह करा") {

            val acc = account.text.toString().trim()
            val nm = name.text.toString().trim()
            val mob = mobile.text.toString().trim()
            val addr = address.text.toString().trim()

            if (acc.isEmpty() || nm.isEmpty() || addr.isEmpty()) {
                Toast.makeText(
                    this,
                    "खाते क्रमांक, नाव आणि पत्ता भरा",
                    Toast.LENGTH_LONG
                ).show()
                return@button
            }

            if (mob.isNotEmpty() &&
                (mob.length != 10 || !mob.all { it.isDigit() })) {
                Toast.makeText(
                    this,
                    "योग्य 10 अंकी मोबाईल क्रमांक भरा",
                    Toast.LENGTH_LONG
                ).show()
                return@button
            }

            val records = JSONArray(
                prefs.getString("accounts", "[]")
            )

            for (i in 0 until records.length()) {
                val old = records.getJSONObject(i)
                if (old.optString("accountNo") == acc) {
                    Toast.makeText(
                        this,
                        "हा खाते क्रमांक आधीच नोंदवलेला आहे",
                        Toast.LENGTH_LONG
                    ).show()
                    return@button
                }
            }

            val record = JSONObject().apply {
                put("accountNo", acc)
                put("name", nm)
                put("mobile", mob)
                put("address", addr)
            }

            records.put(record)

            prefs.edit()
                .putString("accounts", records.toString())
                .apply()

            Toast.makeText(
                this,
                "खातेदार यशस्वीपणे सेव्ह झाला",
                Toast.LENGTH_LONG
            ).show()

            registrationScreen()
        })

        addButton(root, button("नोंदवलेले खातेदार पाहा") {
            accountsScreen()
        })

        addButton(root, button("मुख्य मेनू") {
            homeScreen()
        })

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun accountsScreen() {
        val root = screen()

        root.addView(text("नोंदवलेले खातेदार", 23f))

        val records = JSONArray(
            prefs.getString("accounts", "[]")
        )

        root.addView(
            text("एकूण खातेदार: ${records.length()}", 18f)
        )

        for (i in 0 until records.length()) {
            val r = records.getJSONObject(i)

            val details = TextView(this)
            details.text =
                "खाते क्रमांक: ${r.optString("accountNo")}\n" +
                "नाव: ${r.optString("name")}\n" +
                "मोबाईल: ${r.optString("mobile")}\n" +
                "पत्ता: ${r.optString("address")}"

            details.textSize = 16f
            details.setTextColor(Color.BLACK)
            details.setPadding(dp(10), dp(12), dp(10), dp(12))
            details.setBackgroundColor(Color.WHITE)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, dp(5), 0, dp(5))
            root.addView(details, params)
        }

        addButton(root, button("मागे जा") {
            registrationScreen()
        })

        addButton(root, button("मुख्य मेनू") {
            homeScreen()
        })

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }
}
Test MainActivity Screen
