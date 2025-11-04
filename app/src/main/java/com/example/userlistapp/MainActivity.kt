package com.example.userlistapp // Make sure the package name is correct

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.userlistapp.adapter.UserAdapter
import com.example.userlistapp.model.User
import com.example.userlistapp.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var userAdapter: UserAdapter
    private lateinit var fetchDataButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize Views
        fetchDataButton = findViewById(R.id.button)
        recyclerView = findViewById(R.id.recyclerView)

        // Setup RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        userAdapter = UserAdapter(emptyList())
        recyclerView.adapter = userAdapter

        // Set OnClickListener for the button
        fetchDataButton.setOnClickListener {
            fetchUsers()
        }
    }

    private fun fetchUsers() {
        Toast.makeText(this, "Fetching data...", Toast.LENGTH_SHORT).show()
        RetrofitClient.instance.getUsers().enqueue(object : Callback<List<User>> {
            override fun onResponse(call: Call<List<User>>, response: Response<List<User>>) {
                if (response.isSuccessful) {
                    val users = response.body()
                    if (users != null) {
                        userAdapter.updateUsers(users)
                    }
                } else {
                    Log.e("MainActivity", "Failed to get users: ${response.code()}")
                    Toast.makeText(this@MainActivity, "Failed to load data", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<User>>, t: Throwable) {
                Log.e("MainActivity", "Error fetching users", t)
                Toast.makeText(this@MainActivity, "An error occurred: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
