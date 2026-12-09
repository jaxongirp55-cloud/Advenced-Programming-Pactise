package hotelbooking.api;

import hotelbooking.reliability.FrontDeskEditService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/front-desk/edits")
public class FrontDeskController {
    private final FrontDeskEditService edits;
    public FrontDeskController(FrontDeskEditService edits) { this.edits = edits; }
    @PutMapping("/{entityId}")
    public FrontDeskEditService.EditResult edit(@PathVariable String entityId,
            @RequestHeader("X-Front-Desk-Node") String node, @RequestBody EditRequest request) {
        return edits.record(entityId, node, request.observedVector(), request.payload());
    }
    public record EditRequest(Map<String,Long> observedVector, Map<String,Object> payload) { }
}
