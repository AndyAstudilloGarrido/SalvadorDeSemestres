package com.example.salvadordesemestres.vistas.vistas;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import com.example.salvadordesemestres.R;

/**
 * Activity principal que gestiona el cronómetro de estudio, el Spinner de tiempos y el acelerómetro.
 * @param Ninguno
 * @return void no retorna nada.
 * @throws Exception no cuenta con exceptiones controladas.
 */
public class PantallaPrincipal extends AppCompatActivity implements SensorEventListener {

    EditText etTemaEstudio, etDescripcionFinal;
    Spinner spinnerMinutos;
    TextView tvCronometro;

    Button btnIniciarTimer, btnIrHistorial, btnDetenerTimer, btnIrPerfil;

    CountDownTimer temporizador;
    String ultimoTemaTerminado = "";
    String ultimoTiempoTerminado = "";
    String ultimaDescrpcion = "";
    boolean cronometroCorriendo = false;
    boolean estaPausado = false;
    long tiempoMilisegundos = 0;
    String temaActual = "";
    String tiempoElegidoString = "";

    private SensorManager sensorManager;
    private Sensor acelerometro;
    private long ultimaVezAgitado = 0;
    String ultimaClaveFirebase = "";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pantalla_principal);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etTemaEstudio = findViewById(R.id.etTemaEstudio);
        spinnerMinutos = findViewById(R.id.spinnerMinutos);
        tvCronometro = findViewById(R.id.tvCronometro);
        btnIniciarTimer = findViewById(R.id.btnIniciarTimer);
        btnIrHistorial = findViewById(R.id.btnIrHistorial);
        btnDetenerTimer = findViewById(R.id.btnDetenerTimer);
        etDescripcionFinal = findViewById(R.id.etDescripcionFinal);
        btnIrPerfil = findViewById(R.id.btnIrPerfil);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager !=null){
            acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        etDescripcionFinal.setVisibility(View.GONE);
        /**
         * Gestiona el inicio y pausa del cronómetro y cambia el estado visual del botón
         * @param v La vista (botón) que fue pulsado
         * @return void No retorna valor alguno
         * @throws no cuenta con exceptiones controladas
         */
        btnIniciarTimer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (cronometroCorriendo) {
                    temporizador.cancel();
                    cronometroCorriendo = false;
                    estaPausado = true;
                    btnIniciarTimer.setText("Retomar Estudio");
                    Toast.makeText(PantallaPrincipal.this, "Tiempo Pausado", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (estaPausado) {
                    estaPausado = false;
                    btnIniciarTimer.setText("Pausar");
                    iniciarCronometro(temaActual);
                    return;
                }

                String tema = etTemaEstudio.getText().toString().trim();
                String opcionElegida = spinnerMinutos.getSelectedItem().toString();
                String minutosStr = opcionElegida.replace(" minutos", "");
                minutosStr = minutosStr.replace(" minuto", "");

                tiempoElegidoString = minutosStr;

                if (tema.isEmpty()) {
                    Toast.makeText(PantallaPrincipal.this, "Complete los campos", Toast.LENGTH_SHORT).show();
                    return;
                }
                temaActual = tema;
                int minutosInt = Integer.parseInt(minutosStr);
                tiempoMilisegundos = minutosInt * 60000L;

                btnIniciarTimer.setText("Pausar");
                iniciarCronometro(temaActual);
            }
        });

        /**
         * reinicia los valores del temporizador a cero y
         * restaura la interfaz visual a su estado inicial
         * @param v La vista (botón) que fue pulsado
         * @return void No retorna ningún valor
         * @throws no cuenta con exceptiones controladas
         */
        btnDetenerTimer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(cronometroCorriendo || estaPausado){
                    if(temporizador != null) temporizador.cancel();
                    cronometroCorriendo = false;
                    estaPausado = false;
                    tiempoMilisegundos = 0;
                    tvCronometro.setText("00:00");
                    btnIniciarTimer.setText("Empezar a Estudiar");
                    tvCronometro.clearAnimation();
                    Toast.makeText(PantallaPrincipal.this, "No dejes de Estudiar, Retómalo cuando puedas", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(PantallaPrincipal.this, "No estas estudiando, ¿que quieres detener?", Toast.LENGTH_SHORT).show();
                }
            }
        });

        /**
         * Guarda los datos de la última sesión en la memoria global
         * y redirige a la pantalla de historial de estudio
         * @param v La vista (botón) que fue pulsado
         * @return void No retorna ningún valor
         * @throws no cuenta con exceptiones controladas
         */
        btnIrHistorial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String notaPersonalizada = etDescripcionFinal.getText().toString().trim();

                if (!notaPersonalizada.isEmpty() && !ultimaClaveFirebase.isEmpty()) {
                    DatabaseReference mDatabase = FirebaseDatabase.getInstance("https://salvadordesemestres-9d9fb-default-rtdb.firebaseio.com").getReference("sesiones");
                    mDatabase.child(ultimaClaveFirebase).child("descripcion").setValue(notaPersonalizada); // sin tilde para que coincida con el POJO
                    ultimaClaveFirebase = "";
                }

                if (!ultimoTemaTerminado.isEmpty()) {
                    String notaFinal = notaPersonalizada.isEmpty() ? "Sesión completada" : notaPersonalizada;
                    String registro = ultimoTemaTerminado + " | " + notaFinal + " | " + ultimoTiempoTerminado;
                    DatosGlobales.historialCompleto.add(registro);
                    ultimoTemaTerminado = "";
                }

                Intent intent = new Intent(PantallaPrincipal.this, HistorialDeEstudio.class);
                startActivity(intent);

                etDescripcionFinal.setVisibility(View.GONE);
                etDescripcionFinal.setText("");
            }
        });

        /**
         * nos redirige a traves de un intent a la pantalla de perfil de usuario
         * @param v La vista (botón) que fue pulsado
         * @return void No retorna ningún valor
         * @throws no cuenta con exceptiones controladas
         */
        btnIrPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PantallaPrincipal.this, PerfilUsuario.class);
                startActivity(intent);
            }
        });

        android.view.animation.Animation animEntrada = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.slide_up_fade);
        findViewById(R.id.cardCronometro).startAnimation(animEntrada);
    }

    /**
     * Inicia un CountDownTimer con el tiempo en milisegundos seleccionado y actualiza la UI.
     * @param tema El nombre del ramo o materia que el usuario va a estudiar.
     * @return void no retorna nada
     * @throws Exception no cuenta con exceptiones controladas.
     */
    private void iniciarCronometro(String tema){
        temporizador = new CountDownTimer(tiempoMilisegundos, 1000) {
            @Override
            public void onFinish() {
                cronometroCorriendo = false;
                tvCronometro.setText("00:00");
                btnIniciarTimer.setText("Empezar a Estudiar");
                ultimoTemaTerminado = temaActual;
                ultimoTiempoTerminado = tiempoElegidoString + " Minutos";
                etDescripcionFinal.setVisibility(View.VISIBLE);

                DatosGlobales.totalSesiones++;
                DatosGlobales.totalMinutos = DatosGlobales.totalMinutos + Integer.parseInt(tiempoElegidoString);

                Toast.makeText(PantallaPrincipal.this, "Terminaste de estudiar: " + tema , Toast.LENGTH_SHORT).show();

                android.content.SharedPreferences preferencias = getSharedPreferences("MisSesiones", MODE_PRIVATE);
                String correoActual = preferencias.getString("correoUsuario", "");
                if ((correoActual == null || correoActual.isEmpty()) && com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser() != null) {
                    correoActual = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getEmail();
                }

                com.example.salvadordesemestres.vistas.db.UsuarioDbHelper dbHelper = new com.example.salvadordesemestres.vistas.db.UsuarioDbHelper(PantallaPrincipal.this);
                dbHelper.insertarSesion(correoActual, ultimoTemaTerminado, "Sesión completada", ultimoTiempoTerminado);
                dbHelper.guardarRamo(correoActual, ultimoTemaTerminado);

                DatabaseReference mDatabase = FirebaseDatabase.getInstance("https://salvadordesemestres-9d9fb-default-rtdb.firebaseio.com").getReference("sesiones");
                String key = mDatabase.push().getKey();
                if (key != null) {
                    SesionEstudio sesionNube = new SesionEstudio(key, correoActual, ultimoTemaTerminado, "Sesión completada", ultimoTiempoTerminado);
                    mDatabase.child(key).setValue(sesionNube);
                    ultimaClaveFirebase = key;
                }
            }

            @Override
            public void onTick(long tiempoRestante) {
                tiempoMilisegundos = tiempoRestante;
                actualizarTextoCronometro();
            }
        }.start();

        android.view.animation.Animation animPulso = android.view.animation.AnimationUtils.loadAnimation(PantallaPrincipal.this, R.anim.pulso_reloj);
        tvCronometro.startAnimation(animPulso);

        cronometroCorriendo = true;
        Toast.makeText(this, "Empezando a estudiar: " + tema, Toast.LENGTH_SHORT).show();
    }

    /**
     * Formatea el tiempo restante en milisegundos a un formato de reloj legible (MM:SS).
     * @param Ninguno
     * @return void no retorna nada
     * @throws Exception no cuenta con exceptiones controladas.
     */
    private void actualizarTextoCronometro(){
        int minutos = (int) (tiempoMilisegundos / 1000) / 60;
        int segundos = (int) (tiempoMilisegundos / 1000) % 60;

        String tiempoFormateado = String.format("%02d:%02d", minutos , segundos);
        tvCronometro.setText((tiempoFormateado));
    }

    /**
     * Captura las lecturas del acelerómetro en tiempo real y muestra un mensaje motivacional si detecta una sacudida fuerte.
     * @param event El evento del sensor con las coordenadas X, Y y Z.
     * @return void no retorna nada
     * @throws Exception no cuenta con exceptiones controladas.
     */
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            double aceleracionG = Math.sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH;

            if (aceleracionG > 2.5) {
                long tiempoActual = System.currentTimeMillis();

                if (tiempoActual - ultimaVezAgitado > 3000) {
                    ultimaVezAgitado = tiempoActual;

                    Toast.makeText(this, "Calmate todo esta bien, respira", Toast.LENGTH_LONG).show();
                }
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    /**
     * Registra y enciende el escuchador del acelerómetro cuando la pantalla está activa.
     * @param Ninguno
     * @return void no retorna nada
     * @throws Exception no cuenta con exceptiones controladas.
     */
    @Override
    protected void onResume() {
        super.onResume();
        if (acelerometro != null) {
            sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    /**
     * Apaga y desregistra el oyente del sensor acelerómetro para no gastar batería cuando la app pasa a segundo plano.
     * @param Ninguno
     * @return void no retorna nada
     * @throws Exception no cuenta con exceptiones controladas.
     */
    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }
}