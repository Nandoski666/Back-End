package co.edu.unbosque.controller;


import co.edu.unbosque.entity.TipoUsuario;

import co.edu.unbosque.service.api.TipoUsuarioServiceAPI;
import co.edu.unbosque.utils.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//@CrossOrigin(origins = "http://localhost:8181",maxAge = 3600)
@RestController
@RequestMapping("/tipoTipoUsuario")
public class TipoUsuarioRestController {

    @Autowired
    private TipoUsuarioServiceAPI tipoTipoUsuarioServiceAPI;

    @GetMapping(value="/getAll")
    //ResponseEntity List<TipoUsuario> getAll(){
    public List<TipoUsuario> getAll(){
        return tipoTipoUsuarioServiceAPI.getAll();
    }


    @PostMapping(value="/saveTipoUsuario")
    public ResponseEntity<TipoUsuario> save(@RequestBody TipoUsuario tipoTipoUsuario){
        TipoUsuario obj = tipoTipoUsuarioServiceAPI.save(tipoTipoUsuario);
        return new ResponseEntity<TipoUsuario>(obj, HttpStatus.OK); // 200
    }

    @GetMapping(value="/findRecord/{id}")
    public ResponseEntity<TipoUsuario> getTipoUsuarioById(@PathVariable Long id)
            throws ResourceNotFoundException {
        TipoUsuario tipoTipoUsuario = tipoTipoUsuarioServiceAPI.get(id);
        if (tipoTipoUsuario == null){
            new ResourceNotFoundException("Record not found for <TipoUsuario>"+id);
        }
        return ResponseEntity.ok().body(tipoTipoUsuario);
    }

    @DeleteMapping(value="/deleteTipoUsuario/{id}")
    public ResponseEntity<TipoUsuario> delete(@PathVariable Long id){
        TipoUsuario tipoTipoUsuario = tipoTipoUsuarioServiceAPI.get(id);
        if (tipoTipoUsuario != null){
            tipoTipoUsuarioServiceAPI.delete(id);
        }else{
            return new ResponseEntity<TipoUsuario>(tipoTipoUsuario, HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<TipoUsuario>(tipoTipoUsuario, HttpStatus.OK);
    }
}