package com.nabil.storeAbdhu

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.abdhu.storeabdhu.AddActivity
import com.abdhu.storeabdhu.Product
import com.abdhu.storeabdhu.ProductAdapter
import com.abdhu.storeabdhu.R
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import java.lang.Exception


class MainActivity : AppCompatActivity() {
    lateinit var productList: ArrayList<Product>
    lateinit var productAdapter: ProductAdapter
    lateinit var searchProduct: EditText
    lateinit var sortPrice: Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
//        initComponent()
        val recProduct = findViewById<RecyclerView>(R.id.recProduct)
        val fab = findViewById<FloatingActionButton>(R.id.fab)
        val swipeLayout = findViewById<SwipeRefreshLayout>(R.id.swipeLayout)
        searchProduct = findViewById(R.id.editsearch)
        sortPrice = findViewById(R.id.btnPrice)
        productList = ArrayList()
        productAdapter = ProductAdapter(productList)
        recProduct.adapter = productAdapter
        fab.setOnClickListener {
            val intentAdd = Intent(
                this@MainActivity,
                AddActivity::class.java
            )
            startActivity(intentAdd)
        }

        swipeLayout.setOnRefreshListener {
            getAllProduct()
            swipeLayout.isRefreshing
        }

        getAllProduct()


        searchProduct.addTextChangedListener(
            object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    if (s != null) {
                        getSearchProduct(s.toString())

                    }
                }

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {

                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

                }


            }
        )

    }

    private fun getSearchProduct(query: String) {
        val urlSearchProduct = "http://10.0.2.2/backendstorenabil/searchproduct.php?search= $query"
        val queue = Volley.newRequestQueue(this@MainActivity)
        val request = StringRequest(Request.Method.GET, urlSearchProduct, { response ->
            val jsonArray = JSONArray()
            val searchNameP = ArrayList<Product>()
            for (i in 0 until jsonArray.length()) {
                val resObj = jsonArray.getJSONObject(i)
                val itemProduct = Product(
                    resObj.getString("name"),
                    "harga Rp" + resObj.getString("price"),
                    "promo Rp" + resObj.getString("promo"),
                    resObj.getString("description"),
                    resObj.getString("image")
                )
                searchNameP.add(itemProduct)
            }
            productAdapter.updateProduct(searchNameP)
        }, {
            Toast.makeText(this@MainActivity, "Product not Found", Toast.LENGTH_LONG).show()
        })
    }

    private fun getAllProduct() {
        //10.126.39.168

        val urlAllProduct = "http://10.0.2.2/backendstorenabil/allproduct.php"
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val queue = Volley.newRequestQueue(this@MainActivity)
        val request = JsonArrayRequest(Request.Method.GET, urlAllProduct, null, { response ->
            progressBar.visibility = View.GONE
            try {
                for (i in 0 until response.length()) {
                    val resObj = response.getJSONObject(i)
                    val pName = resObj.getString("name")
                    val pPrice = "Harga Rp" + resObj.getString("price")
                    val pPromo = "Promo Rp" + resObj.getString("promo")
                    val pDesc = resObj.getString("description")
                    val pImage = resObj.getString("image")
                    productList.add(Product(pName, pPrice, pPromo, pDesc, pImage))
                    productAdapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {

            }
        }, { error ->
            Toast.makeText(
                this@MainActivity,
                "Gagal Mendapatkan Data dari Server",
                Toast.LENGTH_LONG
            ).show()

        })
        queue.add(request)
    }
}