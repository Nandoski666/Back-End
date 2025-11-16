package co.edu.unbosque.controller;


import co.edu.unbosque.entity.Categoria;

import co.edu.unbosque.service.api.CategoriaServiceAPI;
import co.edu.unbosque.utils.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//@CrossOrigin(origins = "http://localhost:8181",maxAge = 3600)
@RestController
@RequestMapping("/categoria")
public class CategoriaRestController {

    @Autowired
    private CategoriaServiceAPI categoriaServiceAPI;

    @GetMapping(value="/getAll")
    //ResponseEntity List<Categoria> getAll(){
    public List<Categoria> getAll(){
        return categoriaServiceAPI.getAll();
    }


    @PostMapping(value="/saveCategoria")
    public ResponseEntity<Categoria> save(@RequestBody Categoria Categoria){
        Categoria obj = categoriaServiceAPI.save(Categoria);
        return new ResponseEntity<Categoria>(obj, HttpStatus.OK); // 200
    }

    @GetMapping(value="/findRecord/{id}")
    public ResponseEntity<Categoria> getCategoriaById(@PathVariable Long id)
            throws ResourceNotFoundException {
        Categoria Categoria = categoriaServiceAPI.get(id);
        if (Categoria == null){
            new ResourceNotFoundException("Record not found for <Categoria>"+id);
        }
        return ResponseEntity.ok().body(Categoria);
    }

    @DeleteMapping(value="/deleteCategoria/{id}")
    public ResponseEntity<Categoria> delete(@PathVariable Long id){
        Categoria Categoria = categoriaServiceAPI.get(id);
        if (Categoria != null){
            categoriaServiceAPI.delete(id);
        }else{
            return new ResponseEntity<Categoria>(Categoria, HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<Categoria>(Categoria, HttpStatus.OK);
    }
}