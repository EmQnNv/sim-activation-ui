package com.example.sim.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.facesdk.facerecognitionsdk.kit.ImageUtils

class MainActivity : ComponentActivity() {
    private val vm: CheckViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val state by vm.state.collectAsState()
                val pick = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
                    uri?.let { vm.check(ImageUtils.decodeUri(this, it)) }
                }
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text("SIM activation", style = MaterialTheme.typography.headlineSmall)
                    when (val s = state) {
                        CheckState.Idle -> Text("Pick a photo of the subscriber.")
                        CheckState.Working -> Text("Checking...")
                        is CheckState.Passed -> Text("Pass: ${s.name} (%.2f)".format(s.similarity))
                        is CheckState.Failed -> Text("Not passed: ${s.reason}")
                    }
                    Button(onClick = { pick.launch("image/*") }) { Text("Choose photo") }
                    Button(onClick = vm::reset) { Text("Reset") }
                }
            }
        }
    }
}
