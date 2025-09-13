package com.upn.movil3431

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.database.*
import com.upn.movil3431.entities.Music
import com.upn.movil3431.ui.theme.Movil3431Theme

class MusicDatabaseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val musicList = remember { mutableStateListOf<Music>() }

            val database = FirebaseDatabase.getInstance()
            val myRef = database.getReference("music")

            // 🎶 Canciones predeterminadas
            val defaultMusic = listOf(
                Music("", "MIL BOTELLAS", "ARMONIA 10"),
                Music("", "AMOR", "AGUA MARINA"),
                Music("", "VETE YA", "ZAFIRO"),
                Music("", "SERPIENTE", "CARIBEÑOS"),
                Music("", "MIL AMORES", "CARIBEÑOS"),
                Music("", "TREMOR", "MARTIN GARRIX")
            )

            // 🔹 Inserta solo si está vacío
            myRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!snapshot.exists()) {
                        for (item in defaultMusic) {
                            val newChild = myRef.push()
                            item.id = newChild.key ?: ""
                            newChild.setValue(item)
                        }
                        Log.d("Firebase", "✅ Canciones insertadas")
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("Firebase", " Error: ${error.message}")
                }
            })

            // 🔹 Listener en tiempo real
            myRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    musicList.clear()
                    for (item in snapshot.children) {
                        val music = item.getValue(Music::class.java)
                        if (music != null) {
                            musicList.add(music)
                        }
                    }
                    Log.d("Firebase", "🎶 Total canciones: ${musicList.size}")
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("Firebase", " Error leyendo: ${error.message}")
                }
            })

            Movil3431Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Text(
                            text = "🎼 Lista de Canciones",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(12.dp)
                        )

                        if (musicList.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(musicList) { music ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(
                                                    text = music.name,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    text = music.artista,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }
                                            Text(
                                                text = "🎵",
                                                style = MaterialTheme.typography.titleLarge
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
