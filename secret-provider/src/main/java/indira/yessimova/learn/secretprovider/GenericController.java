package indira.yessimova.learn.secretprovider;

import jakarta.validation.constraints.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

@Controller
@Slf4j
public class GenericController {

    private final Map<String, String> messages = new ConcurrentHashMap<String, String>();
    private final AtomicReference<String> host = new AtomicReference<String>();

    @PostMapping("/send")
    public String sendMessage(@RequestParam String message, @RequestParam String appUrl, Model model) {
        String uuid = UUID.randomUUID().toString();
        messages.put(uuid, message);
        host.set(appUrl);
        String url = appUrl +"/read/" + uuid;

        log.info("Sending message [{}] to receiver", url);
        model.addAttribute("response", "Ok");
        return "home";
    }

    @GetMapping("/home")
    public String home(Model model) {
        return "home";
    }

    @GetMapping("/read/{id}")
    public String read(@PathVariable @Pattern(
            regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-4[0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$",
            message = "Must be a valid UUIDv4"
    ) String id, Model model) {
        String message = messages.remove(id);
        if (message == null) {
            message = "404 Message Not Found";
        }
        model.addAttribute("message", message);
        return "home";
    }
}
