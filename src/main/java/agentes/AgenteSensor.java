package agentes;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;
import java.util.Random;

/**
 * Agente Sensor: simula la lectura periódica de la temperatura del hogar
 * y envía los datos al agente coordinador mediante mensajes ACL INFORM.
 */
public class AgenteSensor extends Agent {

    private static final int TEMPERATURA_MIN = 18;
    private static final int TEMPERATURA_MAX = 38;
    private static final long INTERVALO_MS = 3000;

    private final Random generador = new Random();

    @Override
    protected void setup() {
        System.out.println("[Sensor] Agente '" + getLocalName() + "' iniciado.");

        // Tarea periódica cada 3 segundos para simular la lectura de temperatura
        addBehaviour(new TickerBehaviour(this, INTERVALO_MS) {
            @Override
            protected void onTick() {
                int temperatura = TEMPERATURA_MIN
                        + generador.nextInt(TEMPERATURA_MAX - TEMPERATURA_MIN + 1);

                enviarLectura(temperatura);
            }
        });
    }

    private void enviarLectura(int temperatura) {
        try {
            // Se usa INFORM porque el sensor reporta un dato medido del entorno
            ACLMessage mensaje = new ACLMessage(ACLMessage.INFORM);
            mensaje.addReceiver(new AID("coordinador", AID.ISLOCALNAME));
            mensaje.setContent(String.valueOf(temperatura));
            send(mensaje);

            System.out.println("[Sensor] Temperatura medida: " + temperatura
                    + " °C -> Enviada al coordinador.");
        } catch (Exception e) {
            System.err.println("[Sensor] Error al enviar lectura: " + e.getMessage());
        }
    }

    @Override
    protected void takeDown() {
        System.out.println("[Sensor] Agente '" + getLocalName() + "' detenido.");
    }
}
