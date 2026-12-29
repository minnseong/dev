package minnseong.crypto;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

@Controller
@RequestMapping("/crypto")
public class CryptoController {

    private final CryptoService cryptoService;

    public CryptoController(CryptoService cryptoService) {
        this.cryptoService = cryptoService;
    }

    @GetMapping
    public String index() {
        return "crypto/index";
    }

    @PostMapping("/process")
    @EncryptedApi
    @ResponseBody
    public Map<String, String> process(@RequestBody CryptoRequest request) {
        return cryptoService.getPersonalData(request.getUserId());
    }
}
