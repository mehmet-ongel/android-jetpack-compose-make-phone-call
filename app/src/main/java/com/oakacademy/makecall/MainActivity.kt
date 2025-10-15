package com.oakacademy.makecall

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.oakacademy.makecall.ui.theme.MakeCallTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MakeCallTheme {

                MainCallScreen(this)

            }
        }
    }
}

@Composable
fun MainCallScreen(context: ComponentActivity) {

    val snackBarState = remember { SnackbarHostState() }
    var phoneNumber by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    var snackBarResult by remember { mutableStateOf<SnackbarResult?>(null) }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { permissionResult ->

        if (permissionResult){
            makeCall(context,phoneNumber)
        }else{
            coroutineScope.launch {
                snackBarResult = snackBarState.showSnackbar(
                    message = "Please grant call permission to use this feature",
                    actionLabel = "Allow",
                    withDismissAction = true,
                    duration = SnackbarDuration.Indefinite
                )
            }

        }

    }

    LaunchedEffect(snackBarResult) {

        snackBarResult?.let { result ->

            if (result == SnackbarResult.ActionPerformed){
                callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                snackBarResult = null
            }

        }

    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackBarState)
        }
    ) { contentPadding ->

        Column(
            modifier = Modifier.fillMaxSize().padding(contentPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = {phoneNumber = it},
                label = {Text("Enter a phone number")},
                modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Done
                )
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    if (phoneNumber.isNotEmpty()){
                        checkAndRequestCallPermission(
                            context,
                            phoneNumber,
                            callPermissionLauncher
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(start = 32.dp, end = 32.dp).height(60.dp)
            ) {
                Text("Call", fontSize = 18.sp)
            }

        }
    }

}

private fun checkAndRequestCallPermission(
    context: ComponentActivity,
    phoneNumber: String,
    callPermissionLauncher: ActivityResultLauncher<String>
){

    if (context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)){

        if (ContextCompat.checkSelfPermission(
            context,
                Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED
        ){
            makeCall(context,phoneNumber)
        }else{
            callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
        }

    }else{
        Toast.makeText(context,"This device does not support phone calls.", Toast.LENGTH_SHORT).show()
    }

}

private fun makeCall(
    context: ComponentActivity,
    phoneNumber : String
){

    //Intent
    val callIntent = Intent(Intent.ACTION_DIAL).apply {
        data = "tel:$phoneNumber".toUri()
    }
    context.startActivity(callIntent)

}















