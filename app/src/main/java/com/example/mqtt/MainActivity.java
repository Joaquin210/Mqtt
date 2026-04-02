package com.example.mqtt;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.eclipse.paho.client.mqttv3.*;

public class MainActivity extends AppCompatActivity {

    MqttClient client;
    EditText editMensaje;
    TextView txtRecibido;

    String topic = "test/mensaje";
    String serverURI = "tcp://192.168.0.9:1883";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editMensaje = findViewById(R.id.editSendMsj);
        txtRecibido = findViewById(R.id.textBrokerMqtt);

        conectar();
    }

    private void conectar() {

        new Thread(() -> {
            try {
                String clientId = MqttClient.generateClientId();

                client = new MqttClient(serverURI, clientId, null);

                MqttConnectOptions options = new MqttConnectOptions();
                options.setAutomaticReconnect(true);
                options.setCleanSession(true);

                client.connect(options);

                runOnUiThread(() -> txtRecibido.setText("Conectado"));

                suscribirse();

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> txtRecibido.setText("Error conexión"));
            }
        }).start();
    }

    private void suscribirse() {
        try {

            client.subscribe(topic);

            client.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    runOnUiThread(() -> txtRecibido.setText("Conexión perdida"));
                }

                @Override
                public void messageArrived(String topic, MqttMessage message) {
                    String msg = new String(message.getPayload());

                    runOnUiThread(() ->
                            txtRecibido.setText("Recibido: " + msg)
                    );
                }

                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {}
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void enviarMensaje(View view) {

        new Thread(() -> {
            try {
                String mensaje = editMensaje.getText().toString();

                MqttMessage message = new MqttMessage(mensaje.getBytes());
                message.setQos(1);

                client.publish(topic, message);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}