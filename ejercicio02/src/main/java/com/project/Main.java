package com.project;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
public class Main {
    public static void main(String[] args) {

        System.out.println("===Inicio del flujo asíncrono con ExecutorService===");

        // Creamos un pool de hilos con 2 hilos y mediante el demon para que funcione de fondo
        ExecutorService exec = Executors.newFixedThreadPool(2, r -> {
            Thread tarea = new Thread(r);
            tarea.setDaemon(true); 
            return tarea;
        });

        try {
            // Tarea 1: Validación de datos
            CompletableFuture<Integer> futura1 = CompletableFuture.supplyAsync(() -> {
                System.out.println("Validacion de datos...");
                // Dato inicial par amodificar mas adelante
                int valorInicial = 10;  
                System.out.println("Datos validos: " + valorInicial);
                return valorInicial;
                // ejecutamos en el pool de hilos
            }, exec);

            // Tarea 2: Procesamiento de datos
            CompletableFuture<Integer> futura2 = futura1.thenApplyAsync(dato -> {
                System.out.println("Procesando dato...");
                // realizamos un calculo sencillo modificando el proporcionado
                int resultado = dato * 2; 
                System.out.println("Resultado procesado: " + resultado);
                return resultado;
                // ejecutamos en el pool de hilos
            }, exec);

            // Tarea 3: Mostrar resultado final
            CompletableFuture<Void> futura3 = futura2.thenAcceptAsync(resultado -> {
                System.out.println("Enviando respuesta al usuario...\nResultado final = " + resultado);
            }, exec);

            // Esperar a que toda la cadena termine 
            futura3.join();

            System.out.println("===Flujo de procesamiento completado===");

        } finally {
            // Cerramos el executor
            exec.shutdown();
        }
    }
}