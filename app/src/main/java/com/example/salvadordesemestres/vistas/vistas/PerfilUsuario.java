package com.example.salvadordesemestres.vistas.vistas;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.salvadordesemestres.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * Activity que calcula y muestra las estadísticas reales del usuario desde Firebase Nube.
 */
public class PerfilUsuario extends AppCompatActivity {

    TextView tvTotalSesiones;
    TextView tvTotalMinutos;

    Button btnCerrarSesion;
    Button btnVolver;
    Button btnActualizarClave;
    Button btnEliminarCuenta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil_usuario);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvTotalSesiones = findViewById(R.id.tvTotalSesiones);
        tvTotalMinutos = findViewById(R.id.tvTotalMinutos);
        btnVolver = findViewById(R.id.btnVolverPerfil);
        btnActualizarClave = findViewById(R.id.btnActualizarClave);
        btnEliminarCuenta = findViewById(R.id.btnEliminarCuenta);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        android.view.animation.Animation animEntrada = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.slide_up_fade);
        findViewById(R.id.cardAvatar).startAnimation(animEntrada);
        findViewById(R.id.cardAcciones).startAnimation(animEntrada);

        android.content.SharedPreferences preferencias = getSharedPreferences("MisSesiones", MODE_PRIVATE);
        String correoActual = preferencias.getString("correoUsuario", "");

        DatabaseReference mDatabase = FirebaseDatabase.getInstance("https://salvadordesemestres-9d9fb-default-rtdb.firebaseio.com").getReference("sesiones");
        mDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int contadorSesiones = 0;
                int sumaMinutos = 0;

                for (DataSnapshot childSnapshot : snapshot.getChildren()) {
                    SesionEstudio sesion = childSnapshot.getValue(SesionEstudio.class);
                    if (sesion != null && sesion.getCorreoUsuario() != null) {
                        if (sesion.getCorreoUsuario().equalsIgnoreCase(correoActual)) {
                            contadorSesiones++;

                            if (sesion.getTiempo() != null) {
                                String soloNumeros = sesion.getTiempo().replaceAll("[^0-9]", "");
                                if (!soloNumeros.isEmpty()) {
                                    sumaMinutos += Integer.parseInt(soloNumeros);
                                }
                            }
                        }
                    }
                }

                tvTotalSesiones.setText("Sesiones completas: " + contadorSesiones);
                tvTotalMinutos.setText("Minutos estudiados: " + sumaMinutos);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                tvTotalSesiones.setText("Sesiones completas: " + DatosGlobales.totalSesiones);
                tvTotalMinutos.setText("Minutos estudiados: " + DatosGlobales.totalMinutos);
            }
        });

        btnVolver.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(android.view.View v){
                finish();
            }
        });

        com.example.salvadordesemestres.vistas.db.UsuarioDbHelper dbHelper = new com.example.salvadordesemestres.vistas.db.UsuarioDbHelper(this);

        btnActualizarClave.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                Intent intent = new Intent(PerfilUsuario.this, CambiarClave.class);
                startActivity(intent);
            }
        });

        btnEliminarCuenta.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                new com.google.android.material.dialog.MaterialAlertDialogBuilder(PerfilUsuario.this)
                        .setTitle("¿Eliminar cuenta permanentemente?")
                        .setMessage("Si eliminas tu cuenta, perderás todo tu progreso e historial. Esta acción no se puede deshacer.")
                        .setPositiveButton("Sí, eliminar cuenta", new android.content.DialogInterface.OnClickListener() {
                            public void onClick(android.content.DialogInterface dialog, int which) {
                                int filasBorradas = dbHelper.eliminarUsuario(correoActual);
                                if (filasBorradas > 0) {
                                    Toast.makeText(PerfilUsuario.this, "Cuenta eliminada correctamente", Toast.LENGTH_SHORT).show();

                                    FirebaseAuth.getInstance().signOut();
                                    preferencias.edit().clear().apply();

                                    Intent intent = new Intent(PerfilUsuario.this, MainActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                }
                            }
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });

        btnCerrarSesion.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(android.view.View v) {
                FirebaseAuth.getInstance().signOut();
                preferencias.edit().clear().apply();

                Toast.makeText(PerfilUsuario.this, "Cerrando sesión", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(PerfilUsuario.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }
}