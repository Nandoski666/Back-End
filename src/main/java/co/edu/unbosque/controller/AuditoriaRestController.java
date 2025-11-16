package co.edu.unbosque.controller;


import co.edu.unbosque.entity.Auditoria;

import co.edu.unbosque.service.api.AuditoriaServiceAPI;
import co.edu.unbosque.utils.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//@CrossOrigin(origins = "http://localhost:8181",maxAge = 3600)
@RestController
@RequestMapping("/auditoria")
public class AuditoriaRestController {

    @Autowired
    private AuditoriaServiceAPI auditoriaServiceAPI;

    @GetMapping(value="/getAll")
    //ResponseEntity List<Auditoria> getAll(){
    public List<Auditoria> getAll(){
        return auditoriaServiceAPI.getAll();
    }


    @PostMapping(value="/saveAuditoria")
    public ResponseEntity<Auditoria> save(@RequestBody Auditoria Auditoria){
        Auditoria obj = auditoriaServiceAPI.save(Auditoria);
        return new ResponseEntity<Auditoria>(obj, HttpStatus.OK); // 200
    }

    @GetMapping(value="/findRecord/{id}")
    public ResponseEntity<Auditoria> getAuditoriaById(@PathVariable Long id)
            throws ResourceNotFoundException {
        Auditoria Auditoria = auditoriaServiceAPI.get(id);
        if (Auditoria == null){
            new ResourceNotFoundException("Record not found for <Auditoria>"+id);
        }
        return ResponseEntity.ok().body(Auditoria);
    }

    @DeleteMapping(value="/deleteAuditoria/{id}")
    public ResponseEntity<Auditoria> delete(@PathVariable Long id){
        Auditoria Auditoria = auditoriaServiceAPI.get(id);
        if (Auditoria != null){
            auditoriaServiceAPI.delete(id);
        }else{
            return new ResponseEntity<Auditoria>(Auditoria, HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<Auditoria>(Auditoria, HttpStatus.OK);
    }
}