package com.example.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.entities.Product;
import com.example.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;




@RestController
/**
* La anotacion @RestController es para que todos los metodos que van a ser
* creados dentro de este
* controlador y reciben peticiones a través del protocolo HTTP, mediante los
* verbos correspondientes
* (GET, POST, PUT, DELETE, PATCH, ect.) devuelvan o reciban datos en formato de
* JSON (JavaScript Object Notation)
*/
@RequestMapping("/products")
/**
* Una API REST esta orientada al recurso, es decir, que el controlador necesita
* que se le especifique
* que recurso va a responder, por ejemplo en esto seria /productos, y en
* dependencia del verbo del protocolo
* HTTP se estaria haciendo una peticion (request) contreta. Por ejemplo: Si el
* verbo es GET, significa
* que estamos solicitando todos los productos al recurso /productos. Si el
* verbo es POST significa que queremos
* recibir un producto en formato JSON, en el cuerpo de la peticion (request) y
* persistirlo (guardarlo)
* en las tablas correspondientes
*/
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    
    // http://localhost:8080/products?/page=0$size=5 

    @GetMapping
    public ResponseEntity<Map<String, Object>> dameProductos(
        @RequestParam(name = "page", required = false) Integer page,
        @RequestParam(name = "size", required = false) Integer size) {

        List<Product> products = null;
        Map<String, Object> responseAsMap = new HashMap<>();
        Sort sort = Sort.by("name");

            // Comprobar si en la peticion (request) me han suministrado los parametros page y size
        if (page != null && size != null) {

            Pageable pageable = PageRequest.of(page, size, sort);

            // Implica devolver los productos paginados, es decir, una pagina de product
             Page<Product> productPage = productService.findAll(pageable);
             products = productPage.getContent();
             responseAsMap.put("productos", products);

        }  else {
            // esto ordenado
            products = productService.findAll(sort);

            responseAsMap.put("productos", products);
        }

        return new ResponseEntity<Map<String,Object>>(responseAsMap, HttpStatus.OK);
    }

    /*
        El metodo siguiente recupera un producto por el id que se recibe com unza variable en la ruta,
        mediante un end point (uri a uri) que llame el formato siguiente

        http://localhost:8080/prodcts/1

        Donde el valor 1 al final del end point seria el id del producto
    */

        @GetMapping("/{id}")
        public ResponseEntity<Map<String, Object>> findProductById(

            @PathVariable(name = "id", required = true) int product_id) {

                Map<String, Object> responseAsMAp = new HashMap<>();
                ResponseEntity<Map<String, Object>> responseEntity = null;

                try {
                    Product product = productService.findById(product_id);
                    if (product != null) {
                        String successMessage = "El producto con id " + product_id + " ha sido encontrado";

                        responseAsMAp.put("successMessage", successMessage);
                        responseAsMAp.put("producto encontrado", product);
                        responseEntity = new ResponseEntity<Map<String,Object>>(responseAsMAp, HttpStatus.OK);

                    } else {
                        String failureMessage = "No ha sido encontrado ningun producto con id: " + product_id;
                        responseAsMAp.put("Error", failureMessage);
                        responseEntity = new ResponseEntity<>(responseAsMAp, HttpStatus.NOT_FOUND);

                    }
                } catch (DataAccessException e) {
                    String errorMessage = "Error grave al buscar el producto con id " 
                            + product_id + " , y la causa mas probable es: " +
                            e.getMostSpecificCause().getMessage();
                    responseAsMAp.put("Error grave", errorMessage);
                    responseEntity = new ResponseEntity<>(responseAsMAp,
                         HttpStatus.INTERNAL_SERVER_ERROR);
                }


            return responseEntity;
        }

        
        // Metodo que recibe por el post el producto para ser persistido, guardado, y que valida el json
        // recibido, para comprobar si esta bien formado o no
    
        @PostMapping
        public ResponseEntity<Map<String, Object>> saveProduct(@Valid @RequestBody Product product,
                         BindingResult result) {

            List<String> mensajeDeError = new ArrayList<>();
            Map<String, Object> responseAsMap = new HashMap<>();
            ResponseEntity<Map<String, Object>> responseEntity = null;

            // Primero comprobar si hay errores en el producto recibido
            if (result.hasErrors()) {
                // Recuperamos los errores que tiene el producto rcibido y se lo informamos al 
                // que realizo la peticion (request) de persistir el producto
                List<ObjectError> objectErrors = result.getAllErrors(); 

                objectErrors.stream().forEach(objectError -> 
                    mensajeDeError.add(objectError.getDefaultMessage()));

                responseAsMap.put("El producto tiene los siguientes errores; ", mensajeDeError);
                responseAsMap.put("Producto mal formado: ", product);
                responseEntity = new ResponseEntity<Map<String,Object>>(responseAsMap, HttpStatus.BAD_REQUEST);
            
                return responseEntity;
            }
            

            //  Persistimos el producto porque si hemos llegadoa este punto es que esta bien formado

            try {
                Product productoPersistido = productService.save(product);
                responseAsMap.put("Mensaje: ", "Producto pesistido exitosamente");
                responseAsMap.put("Producto Persistido: ", productoPersistido);
                responseEntity = new ResponseEntity<Map<String,Object>>(responseAsMap, HttpStatus.CREATED);
            } catch (DataAccessException e) {
                responseAsMap.put("Error grave", "No ha podido ser guardado el producto y la causa mas probable es: " 
                            + e.getMostSpecificCause().getMessage());
                responseEntity = new ResponseEntity<Map<String,Object>>(responseAsMap, HttpStatus.INTERNAL_SERVER_ERROR);
            }

            return responseEntity;
        }
    }

