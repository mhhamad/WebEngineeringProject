package dev.webEng.project1.Controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Services.ResourceSearchService;
import dev.webEng.project1.Strategy.ResourceSearchCriteria;

@RestController
public class Testing {
    
    private final ResourceSearchService searchService;
    

    public Testing(ResourceSearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/test")
    public String test(){
        System.out.println("Test endpoint hit");
        return "Test endpoint hit";
    }
    @GetMapping("/testadmin")
    public String testAdmin(){
        System.out.println("Test Admin endpoint hit");
        return "Test Admin endpoint hit";
    }
    // @GetMapping("/search")
    // public List<Resource> search (@RequestParam (required = false) String name){
    //     ResourceSearchCriteria criteria = new ResourceSearchCriteria();
    //     criteria.setName(name);
    //     return searchService.search(criteria);
    // }
}
