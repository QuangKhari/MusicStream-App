package com.example.musicstream

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.musicstream.databinding.ActivitySignupBinding
import com.google.firebase.auth.FirebaseAuth
import java.util.regex.Pattern

class SignupActivity : AppCompatActivity() {

    lateinit var binding: ActivitySignupBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.createAccountBtn.setOnClickListener {
            val email = binding.emailEdittext.text.toString()
            val password = binding.passwordEdittext.text.toString()
            val confirmPassword = binding.confirmPasswordEdittext.text.toString()

            if(!Pattern.matches(Patterns.EMAIL_ADDRESS.pattern(),email)){
                binding.emailEdittext.setError("Invalid Email")
                return@setOnClickListener
            }
            if(password.length < 6 ){
                binding.passwordEdittext.setError("Password phai co hon 6 ky tu")
                return@setOnClickListener
            }
            if(!password.equals(confirmPassword)){
                binding.confirmPasswordEdittext.setError("Password khong khop")
                return@setOnClickListener
            }
            createAccountWithFirebase(email,password)


        }
        binding.gotoLoginBtn.setOnClickListener {
            finish()
        }

    }
    fun createAccountWithFirebase(email : String,password : String){
        setInProgress(true)
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email,password).addOnCompleteListener {
            setInProgress(false)
            Toast.makeText(applicationContext,"Tao tai khoan thanh cong",Toast.LENGTH_SHORT).show()
            finish()
        }.addOnFailureListener {
            setInProgress(false)
            Toast.makeText(applicationContext,"Tao tai khoan that bai",Toast.LENGTH_SHORT).show()
        }
    }
    fun setInProgress(Inprogress : Boolean){
        if(Inprogress){
            binding.createAccountBtn.visibility = View.GONE
            binding.progressBar.visibility = View.VISIBLE
        }else{
            binding.createAccountBtn.visibility = View.VISIBLE
            binding.progressBar.visibility = View.GONE
        }
    }
}