package com.fiis.vprm.service;

import java.util.Scanner;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.fazecast.jSerialComm.SerialPort;

@Component
public class ArduinoSerialManager implements CommandLineRunner {

    private final AsistenciaService asistenciaService;

    @Value("${arduino.port.name}")
    private String portName;

    @Value("${arduino.port.baudrate}")
    private int baudRate;

    public ArduinoSerialManager(AsistenciaService asistenciaService) {
        this.asistenciaService = asistenciaService;
    }

    @Override
    public void run(String... args) throws Exception {
        // Ejecuta la lectura en un hilo independiente para no congelar la aplicación web
        new Thread(this::iniciarLecturaSerial).start();
    }

    private void iniciarLecturaSerial() {
        SerialPort comPort = SerialPort.getCommPort(portName);
        comPort.setBaudRate(baudRate);

        if (!comPort.openPort()) {
            System.err.println("[ERROR VPRM] No se pudo abrir el puerto serial: " + portName);
            return;
        }

        System.out.println("[OK VPRM] Puerto serial abierto con éxito: " + portName + " a " + baudRate + " baudios.");

        try (Scanner scanner = new Scanner(comPort.getInputStream())) {
            while (scanner.hasNextLine()) {
                String linea = scanner.nextLine().trim();
                procesarTramaArduino(linea);
            }
        } catch (Exception e) {
            System.err.println("[ERROR VPRM] Error leyendo el flujo serial: " + e.getMessage());
        } finally {
            comPort.closePort();
        }
    }

    private void procesarTramaArduino(String trama) {
        try {
            // Ejemplo de tramas esperadas desde el Arduino Mega:
            // "HUELLA:1,2" -> Módulo 1 leyó la Huella ID 2
            // "PRESENCIA:2,1" -> Módulo 2 detectó presencia (1 = Sí, 0 = No)
            
            if (trama.startsWith("HUELLA:")) {
                String[] datos = trama.replace("HUELLA:", "").split(",");
                Integer moduloId = Integer.parseInt(datos[0]);
                Integer huellaId = Integer.parseInt(datos[1]);
                asistenciaService.registrarHuellaEnPuesto(moduloId, huellaId);
            } 
            else if (trama.startsWith("PRESENCIA:")) {
                String[] datos = trama.replace("PRESENCIA:", "").split(",");
                Integer moduloId = Integer.parseInt(datos[0]);
                boolean detectado = "1".equals(datos[1]);
                asistenciaService.actualizarPresenciaSensor(moduloId, detectado);
            }
        } catch (Exception e) {
            System.err.println("[WARN VPRM] Trama corrupta o desconocida recibida: " + trama);
        }
    }
}