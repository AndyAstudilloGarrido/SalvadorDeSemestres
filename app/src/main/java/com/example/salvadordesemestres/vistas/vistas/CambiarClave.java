package com.example.salvadordesemestres.vistas.vistas;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.salvadordesemestres.R;
import com.example.salvadordesemestres.vistas.db.UsuarioDbHelper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Activity encargada de actualizar la contraseña del usuario activo en SQLite y Firebase Nube.
 * @param Ninguno
 * @return void no retorna nada
 * @throws Exception no cuenta con exceptiones controladas
 */
public class CambiarClave extends AppCompatActivity {

    EditText etClaveNueva;
    EditText etConfirmarClave;
    Button btnGuardarClave;
    Button btnVolverCambiarClave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cambiar_clave);
        getWindow().setFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE, android.view.WindowManager.LayoutParams.FLAG_SECURE);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etClaveNueva = findViewById(R.id.etNuevaContrasena);
        etConfirmarClave = findViewById(R.id.etConfirmarContrasena);
        btnGuardarClave = findViewById(R.id.btnActualizarClave);
        btnVolverCambiarClave = findViewById(R.id.btnVolverCambiarClave);

        UsuarioDbHelper dbHelper = new UsuarioDbHelper(this);

        android.content.SharedPreferences preferencias = getSharedPreferences("MisSesiones", MODE_PRIVATE);
        String correoActual = preferencias.getString("correoUsuario", "");

        btnVolverCambiarClave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        /**
         * Captura la nueva contraseña, valida coincidencia y la actualiza en SQLite y Firebase.
         * @param v La vista (botón) que fue pulsado
         * @return void No retorna ningún valor
         * @throws no cuenta con exceptiones controladas
         */
        btnGuardarClave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nuevaClave = etClaveNueva.getText().toString().trim();
                String confirmarClave = etConfirmarClave.getText().toString().trim();

                if (nuevaClave.isEmpty() || confirmarClave.isEmpty()) {
                    Toast.makeText(CambiarClave.this, "Por favor, completa ambos campos", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (nuevaClave.length() < 6) {
                    Toast.makeText(CambiarClave.this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!nuevaClave.equals(confirmarClave)) {
                    Toast.makeText(CambiarClave.this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
                    return;
                }

                // 1. Actualizar en SQLite Local
                int filasActualizadas = dbHelper.actualizarContrasena(correoActual, nuevaClave);

                // 2. Actualizar en Firebase Auth Nube
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                if (user != null) {
                    user.updatePassword(nuevaClave);
                }

                if (filasActualizadas > 0) {
                    Toast.makeText(CambiarClave.this, "Contraseña actualizada", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(CambiarClave.this, "Error al actualizar la contraseña", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}