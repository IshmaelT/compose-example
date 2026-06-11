package com.complycube.complycubesampleapp.compose

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.complycube.sdk.ComplyCubeSdk
import com.complycube.sdk.common.data.ClientAuth
import com.complycube.sdk.common.data.Result
import com.complycube.sdk.common.data.Stage.CustomStage.AddressCapture
import com.complycube.sdk.common.data.Stage.CustomStage.Document
import com.complycube.sdk.common.data.Stage.CustomStage.ProofOfAddress
import com.complycube.sdk.common.data.Stage.CustomStage.SelfiePhoto
import com.complycube.sdk.common.data.Stage.DefaultStage.Complete
import com.complycube.sdk.common.data.Stage.DefaultStage.Welcome
import com.complycube.sdk.presentation.theme.DesignTokenToggle
import com.complycube.sdk.presentation.theme.DesignTokens

class MainActivity : ComponentActivity() {
    
    private var complycubeFlow: ComplyCubeSdk.Builder? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        complycubeFlow = ComplyCubeSdk.Builder(this, ::flowResultHandler)
        complycubeFlow?.withStages(
            Welcome(),
            Document(),
            SelfiePhoto(),
            AddressCapture(useAutoComplete = true),
            ProofOfAddress(),
            Complete(),
        )
        complycubeFlow?.withDesignTokens(
            DesignTokens(animations = DesignTokenToggle(enabled = true)),
        )

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    ComposeSampleScreen {
                        complycubeFlow?.start(
                            ClientAuth(
                                token = "SDK_TOKEN",
                                clientId = "CLIENT_ID"
                            )
                        )
                    }
                }
            }
        }
    }

    private fun flowResultHandler(flowResult: Result?) {
        when(flowResult){
            is Result.Error -> Log.i("CC-RESULT-ERROR", flowResult.toString())
            is Result.Success -> Log.i("CC-RESULT-SUCCESS", flowResult.toString())
            is Result.Canceled -> Log.i("CC-RESULT-CANCELLED", flowResult.toString())
            else -> Log.i("CC-RESULT-ERROR", flowResult.toString())
        }
    }
}

@Composable
fun ComposeSampleScreen(onStartVerification: () -> Unit) {
    ConstraintLayout(modifier = Modifier.fillMaxSize()) {
        val (text, button) = createRefs()

        Text(
            text = "ComplyCube Compose Sample",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.constrainAs(text) {
                top.linkTo(parent.top, margin = 32.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        )

        Button(
            onClick = onStartVerification,
            modifier = Modifier.constrainAs(button) {
                centerTo(parent)
            }
        ) {
            Text("Start Verification")
        }
    }
}
