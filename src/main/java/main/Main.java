package main;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.StaleProxyException;

/**
 * Clase principal: inicia el contenedor principal de JADE con su interfaz
 * gráfica (RMA) y registra los tres agentes del hogar inteligente.
 */
public class Main {

    public static void main(String[] args) {
        Runtime runtime = Runtime.instance();

        // Configuración del contenedor principal con la GUI de JADE habilitada
        Profile perfil = new ProfileImpl();
        perfil.setParameter(Profile.MAIN_HOST, "localhost");
        perfil.setParameter(Profile.GUI, "true");

        AgentContainer contenedorPrincipal = runtime.createMainContainer(perfil);

        try {
            // Se inician primero actuador y coordinador para que estén listos al recibir mensajes
            AgentController actuador = contenedorPrincipal.createNewAgent(
                    "actuador", "agentes.AgenteActuador", null);
            AgentController coordinador = contenedorPrincipal.createNewAgent(
                    "coordinador", "agentes.AgenteCoordinador", null);
            AgentController sensor = contenedorPrincipal.createNewAgent(
                    "sensor", "agentes.AgenteSensor", null);

            actuador.start();
            coordinador.start();
            sensor.start();
        } catch (StaleProxyException e) {
            System.err.println("[Main] Error al iniciar los agentes en JADE: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
