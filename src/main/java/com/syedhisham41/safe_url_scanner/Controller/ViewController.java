package com.syedhisham41.safe_url_scanner.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.reactive.result.view.Rendering;

import com.syedhisham41.safe_url_scanner.DTO.ScanRequest;
import com.syedhisham41.safe_url_scanner.Service.ViewService;

import reactor.core.publisher.Mono;

@Controller
public class ViewController {

    private final ViewService viewService;

    public ViewController(ViewService viewService) {
        this.viewService = viewService;
    }

    @GetMapping("/")
    public Mono<Rendering> getHomePage() {
        return Mono.just(
                Rendering.view("index")
                        .modelAttribute("scanRequest", new ScanRequest(""))
                        .build());
    }

    @PostMapping("/scan")
    public Mono<Rendering> scan(@ModelAttribute ScanRequest scanRequest) {

        System.out.println("Received URL from form: '" + scanRequest.getUrl() + "'");

        return viewService.scan(scanRequest)
                .map(response -> Rendering.view("index")
                        .modelAttribute("scanRequest", scanRequest) // needed for form re-display
                        .modelAttribute("result", response.getVerdict().toString())
                        .build());
    }
}
