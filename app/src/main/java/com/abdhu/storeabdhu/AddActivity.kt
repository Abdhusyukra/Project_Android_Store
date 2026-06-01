package com.abdhu.storeabdhu

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.TextUtils
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.VolleyError
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.nabil.storeAbdhu.MainActivity
import org.json.JSONException
import org.json.JSONObject

class AddActivity : AppCompatActivity() {
    lateinit var name: EditText
    lateinit var price: EditText
    lateinit var promo: EditText
    lateinit var desc: EditText
    lateinit var image: EditText
    lateinit var btnAdd: Button
    lateinit var btnBack: Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add)
        name = findViewById(R.id.productName)
        price = findViewById(R.id.productPrice)
        promo = findViewById(R.id.pricePromo)
        desc = findViewById(R.id.productDesc)
        image = findViewById(R.id.productImage)
        btnAdd = findViewById(R.id.btnAdd)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener {
            val intentBack = Intent(this@AddActivity, MainActivity::class.java)
            startActivity(intentBack)
        }
        btnAdd.setOnClickListener {
            val nameP = name.text.toString().trim()
            val priceP = price.text.toString().trim()
            val promoP = promo.text.toString().trim()
            val descP = desc.text.toString().trim()
            val imageP = image.text.toString().trim()
            if (TextUtils.isEmpty(nameP)) {
                name.setError("Please enter product name")
            } else if (TextUtils.isEmpty(priceP)) {
                price.setError("Please enter product price")
            } else if (TextUtils.isEmpty(promoP)) {
                promo.setError("Please enter product promo")
            } else if (TextUtils.isEmpty(descP)) {
                desc.setError("Please enter product description")
            } else if (TextUtils.isEmpty(imageP)) {
                image.setError("Please enter product image")
            } else {
                addNewProduct(nameP, priceP, promoP, descP, imageP)
            }
        }


    }


    private fun addNewProduct(
        nameP: String,
        priceP: String,
        promoP: String,
        descP: String,
        imageP: String
    ) {
        var urlAddProduct = "http://10.0.2.2/backend_store_abdhu/addproduct.php"
        val queue = Volley.newRequestQueue(this@AddActivity)
        val request: StringRequest = object : StringRequest(
            Request.Method.POST, urlAddProduct, object : Response.Listener<String> {
                override fun onResponse(response: String?) {
                    try {
                        val jsonObject = JSONObject(response.toString())
                        Toast.makeText(
                            this@AddActivity,
                            "New Product Successfully Added",
                            Toast.LENGTH_LONG
                        ).show()
                        clearText()
                    } catch (e: JSONException) {
                        e.printStackTrace()
                        Toast.makeText(
                            this@AddActivity,
                            "Error : ,${e.toString()}", Toast.LENGTH_LONG
                        ).show()


                    }
                }


            }, Response.ErrorListener {
                Toast.makeText(
                    this@AddActivity,
                    "New Product failed to add",
                    Toast.LENGTH_LONG
                ).show()
            }) {
            override fun getBodyContentType(): String {
                return "application/x-www-form-url-urlencoded; charset= UTF-8"
            }

            override fun getParams(): Map<String, String>? {
                val params: MutableMap<String, String> = HashMap()
                params.put("name", nameP)
                params.put("price", priceP)
                params.put("promo", promoP)
                params.put("description", descP)
                params.put("image", imageP)
                return params
            }
        }
        queue.add(request)
    }

    fun clearText() {
        name.setText("")
        price.setText("")
        promo.setText("")
        desc.setText("")
        image.setText("")
    }
}


