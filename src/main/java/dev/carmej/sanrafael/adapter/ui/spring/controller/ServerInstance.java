package dev.carmej.sanrafael.adapter.ui.spring.controller;

import java.util.UUID;

/**
 * Genera un identificador único cada vez que la JVM (o el classloader de DevTools)
 * arranca. Se guarda en la sesión al hacer login y se compara en cada petición
 * protegida para invalidar sesiones de arranques anteriores.
 */
public class ServerInstance {
    public static final String STARTUP_ID = UUID.randomUUID().toString();
}
