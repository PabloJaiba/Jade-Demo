package agentes;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * Agente Coordinador: recibe lecturas de temperatura del sensor,
 * evalúa si se supera el umbral de 28 °C y envía órdenes ACL REQUEST al actuador.
 */
public class AgenteCoordinador extends Agent {

    private static final double UMBRAL_TEMPERATURA = 28.0;

    @Override
    protected void setup() {
        System.out.println("[Coordinador] Agente '" + getLocalName() + "' iniciado.");

        // Escucha continuamente mensajes INFORM provenientes del sensor
        final MessageTemplate plantillaInform = MessageTemplate.MatchPerformative(ACLMessage.INFORM);

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage mensaje = receive(plantillaInform);
                if (mensaje == null) {
                    block();
                    return;
                }

                procesarLectura(mensaje);
            }
        });
    }

    private void procesarLectura(ACLMessage mensaje) {
        String contenido = mensaje.getContent();
        if (contenido == null || contenido.trim().isEmpty()) {
            System.err.println("[Coordinador] Mensaje recibido sin contenido válido.");
            return;
        }

        try {
            double temperatura = Double.parseDouble(contenido.trim());
            String orden = (temperatura > UMBRAL_TEMPERATURA) ? "ENCENDER" : "APAGAR";

            System.out.println("[Coordinador] Lectura recibida: " + temperatura
                    + " °C -> Orden al actuador: " + orden);

            enviarOrdenActuador(orden);
        } catch (NumberFormatException e) {
            System.err.println("[Coordinador] Formato de temperatura inválido: '" + contenido + "'");
        } catch (Exception e) {
            System.err.println("[Coordinador] Error al procesar lectura: " + e.getMessage());
        }
    }

    private void enviarOrdenActuador(String orden) {
        // Se usa REQUEST para solicitar al actuador que ejecute una acción
        ACLMessage ordenAcl = new ACLMessage(ACLMessage.REQUEST);
        ordenAcl.addReceiver(new AID("actuador", AID.ISLOCALNAME));
        ordenAcl.setContent(orden);
        send(ordenAcl);
    }

    @Override
    protected void takeDown() {
        System.out.println("[Coordinador] Agente '" + getLocalName() + "' detenido.");
    }
}
