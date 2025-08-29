package com.auo.pip_view

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.auo.pip_view.template.ChildActivity
import com.auo.pip_view.ui.theme.PIP_ViewTheme

class ChildActivity_test : ChildActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PIP_ViewTheme {
//                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//                    Greeting2(
//                        name = "Android",
//                        modifier = Modifier.padding(innerPadding)
//                    )
//                }
                FullScreenImageSecurity()
            }
        }
    }

    override fun attachedParentActivity(): Pair<String, String> {
        val packageName : String = "com.auo.pip_view"
        val className: String = "com.auo.pip_view.MainActivity"
        return Pair<String, String>(packageName, className)
    }
}

@Composable
fun Greeting2(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Composable
fun FullScreenImageSecurity() {
    Image(
        painter = painterResource(id = R.drawable.security),
        contentDescription = "Background Image",
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.FillBounds
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview2() {
    PIP_ViewTheme {
        Greeting2("Android")
    }
}