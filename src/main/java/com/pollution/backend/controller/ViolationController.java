//ViolationController
package com.pollution.backend.controller; 
import com.pollution.backend.model.Violation; 
import com.pollution.backend.repository.ViolationRepository; 
import org.springframework.beans.factory.annotation.Autowired; 
import org.springframework.web.bind.annotation.*; 
import java.util.List; 
@RestController 
@RequestMapping("/api/violations") 
@CrossOrigin(origins = "*") 
public class ViolationController { 
    @Autowired 
    private ViolationRepository violationRepository;
    @GetMapping 
    public List<Violation> getAllViolations() { 
        return violationRepository.findAll(); 
    } 
}