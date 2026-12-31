package minnseong.crypto;

import minnseong.crypto.common.Encrypted;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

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

    /** 예시 1: ApiResponseVO를 반환하는 API */
    @Encrypted
    @PostMapping("/api-response")
    @ResponseBody
    public ApiResponseVO apiResponse(@RequestBody CryptoRequest request) {
        return ApiResponseVO.success(cryptoService.getPersonalData(request.getUserId()));
    }

    /** 예시 2: ModelAndView("jsonView")에 값을 여러 번 담는 API */
    @Encrypted
    @GetMapping("/model-and-view")
    public ModelAndView modelAndView(@RequestParam String userId) {
        Map<String, String> data = cryptoService.getPersonalData(userId);

        ModelAndView mav = new ModelAndView("jsonView");
        mav.addObject("userId", userId);
        mav.addObject("name", data.get("name"));
        mav.addObject("phone", data.get("phone"));
        return mav;
    }

    /** 예시 3: @Encrypted가 없으면 평문 그대로 나간다 */
    @GetMapping("/plain")
    @ResponseBody
    public ApiResponseVO plain() {
        return ApiResponseVO.success(Map.of("notice", "공개해도 되는 내용"));
    }
}
