package com.biblioteca.config;

import com.biblioteca.dao.AutorDao;
import com.biblioteca.dao.CategoriaDao;
import com.biblioteca.dao.JdbcAutorDao;
import com.biblioteca.dao.JdbcCategoriaDao;
import com.biblioteca.dao.JdbcLibroDao;
import com.biblioteca.dao.LibroDao;
import com.biblioteca.service.AutorService;
import com.biblioteca.service.CategoriaService;
import com.biblioteca.service.LibroService;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/** Arranque de la aplicación: crea el pool, los DAO y los servicios (inyección manual). */
@WebListener
public class AppContextListener implements ServletContextListener {

    public static final String AUTOR_SERVICE = "autorService";
    public static final String LIBRO_SERVICE = "libroService";
    public static final String CATEGORIA_SERVICE = "categoriaService";

    private HikariDataSource dataSource;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        dataSource = Database.createDataSource();

        AutorDao autorDao = new JdbcAutorDao(dataSource);
        LibroDao libroDao = new JdbcLibroDao(dataSource);
        CategoriaDao categoriaDao = new JdbcCategoriaDao(dataSource);

        ServletContext ctx = event.getServletContext();
        ctx.setAttribute(AUTOR_SERVICE, new AutorService(autorDao, libroDao));
        ctx.setAttribute(LIBRO_SERVICE, new LibroService(libroDao, autorDao, categoriaDao));
        ctx.setAttribute(CATEGORIA_SERVICE, new CategoriaService(categoriaDao));
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (dataSource != null) {
            dataSource.close();
        }
    }
}
