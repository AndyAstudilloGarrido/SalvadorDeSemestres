package com.example.salvadordesemestres.vistas.vistas;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.salvadordesemestres.R;
import com.example.salvadordesemestres.vistas.db.UsuarioContract;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Activity que permite registrar nuevas cuentas de usuario,
 * realizando una inserción en la base de datos local SQLite.
 * @param Ninguno
 * @return void no retorna nada
 * @throws Exception no cuenta con exceptiones controladas.
 */
public class RegistroDeUsuarios extends AppCompatActivity {
    private FirebaseAuth mAuth;
    EditText etNombreUsuario;
    EditText etGmail;
    EditText etContrasena;
    EditText etTelefono;
    Button btnRegistrar;
    TextView tvIrALogin;
    Button btnVolverRegistro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro_de_usuarios);
        mAuth = FirebaseAuth.getInstance();
        getWindow().setFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE, android.view.WindowManager.LayoutParams.FLAG_SECURE);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etNombreUsuario = findViewById(R.id.NombreUsuario);
        etGmail = findViewById(R.id.Gmail);
        etContrasena = findViewById(R.id.Contrasena);
        etTelefono = findViewById(R.id.Telefono);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        tvIrALogin = findViewById(R.id.tvIrALogin);
        btnVolverRegistro = findViewById(R.id.btnVolverRegistro);

        tvIrALogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RegistroDeUsuarios.this, InicioDeSesion.class);
                startActivity(intent);
                finish();
            }
        });

        btnVolverRegistro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        /**
         * Captura los datos ingresados y realiza un Insert a SQLite.
         * @param v La vista que fue pulsada
         * @return void No retorna ningún valor.
         * @throws Posible error interno si el correo ya existe
         */
        btnRegistrar.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                String nombre = etNombreUsuario.getText().toString().trim();
                String correo = etGmail.getText().toString().trim();
                String contrasena = etContrasena.getText().toString().trim();
                String telefono = etTelefono.getText().toString().trim();

                if (nombre.isEmpty() || correo.isEmpty() || contrasena.isEmpty() || telefono.isEmpty()){
                    Toast.makeText(RegistroDeUsuarios.this, "Por favor, completar todos los campos", Toast.LENGTH_SHORT).show();
                    return;
                }

                mAuth.createUserWithEmailAndPassword(correo, contrasena)
                        .addOnCompleteListener(RegistroDeUsuarios.this, task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(RegistroDeUsuarios.this, "Registrado con exito", Toast.LENGTH_SHORT).show();

                                com.example.salvadordesemestres.vistas.db.UsuarioDbHelper dbHelper = new com.example.salvadordesemestres.vistas.db.UsuarioDbHelper(RegistroDeUsuarios.this);
                                android.database.sqlite.SQLiteDatabase db = dbHelper.getWritableDatabase();
                                String claveEncriptada = com.example.salvadordesemestres.vistas.db.UsuarioDbHelper.encriptarPBKDF2(contrasena);

                                android.content.ContentValues values = new android.content.ContentValues();
                                values.put(UsuarioContract.UsuarioEntry.COLUMN_NOMBRE, nombre);
                                values.put(UsuarioContract.UsuarioEntry.COLUMN_CORREO, correo);
                                values.put(UsuarioContract.UsuarioEntry.COLUMN_CONTRASENA, claveEncriptada);
                                values.put(UsuarioContract.UsuarioEntry.CLUMN_TELEFONO, telefono);

                                db.insert(UsuarioContract.UsuarioEntry.TABLE_NAME, null, values);
                                db.close();

                                Intent intent = new Intent(RegistroDeUsuarios.this, InicioDeSesion.class);
                                startActivity(intent);
                                finish();
                            } else {
                                String errorAmigable = traducirErrorFirebaseRegistro(task.getException());
                                Toast.makeText(RegistroDeUsuarios.this, errorAmigable, Toast.LENGTH_LONG).show();
                            }
                        });

            }
        });
        android.view.animation.Animation animEntrada = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.slide_up_fade);
        findViewById(R.id.cardFormularioRegistro).startAnimation(animEntrada);
    }
    /**
     * Convierte los errores de registro de Firebase a español.
     */
    private String traducirErrorFirebaseRegistro(Exception e) {
        if (e == null || e.getMessage() == null) return "No se pudo crear la cuenta. Intenta de nuevo.";
        String msg = e.getMessage().toLowerCase();

        if (msg.contains("badly formatted") || msg.contains("invalid-email")) {
            return "El correo debe tener un formato válido (ejemplo: usuario@gmail.com).";
        } else if (msg.contains("already in use") || msg.contains("already-in-use")) {
            return "Este correo ya está registrado por otro usuario.";
        } else if (msg.contains("at least 6 characters") || msg.contains("weak-password")) {
            return "La contraseña debe tener al menos 6 caracteres.";
        } else {
            return "Error al registrar la cuenta: " + e.getLocalizedMessage();
        }
    }
}