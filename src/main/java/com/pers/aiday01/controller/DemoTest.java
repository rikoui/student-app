package com.pers.aiday01.controller;

import ai.z.openapi.ZhipuAiClient;
import ai.z.openapi.service.model.ChatCompletionCreateParams;
import ai.z.openapi.service.model.ChatCompletionResponse;
import ai.z.openapi.service.model.ChatMessage;
import ai.z.openapi.service.model.ChatMessageRole;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Collections;

/**
 * @Title DemoTest
 * @Description TODO
 * @Author Lee
 * @Date 2026-05-26
 */
@RestController
@Slf4j
@RequestMapping("/demo")
public class DemoTest {

    private final ChatClient chatClient;

    @RequestMapping(method = RequestMethod.GET, value = "demo")
    public String demo(@RequestParam String word) {
        ZhipuAiClient client = ZhipuAiClient.builder().ofZHIPU()
                .apiKey("42054504459c4e46ae127287aee26510.h9HWT4OzldqKdh8J").build();

        ChatMessage chatMessage = ChatMessage.builder().role(ChatMessageRole.USER.value()).content("介绍一下你自己").build();
        ChatCompletionCreateParams createParams = ChatCompletionCreateParams.builder().model("glm-5.1")
                .messages(Collections.singletonList(chatMessage)).build();

        ChatCompletionResponse chatCompletion = client.chat().createChatCompletion(createParams);
        if (chatCompletion.isSuccess()) {
            log.info("chatCompletion------------->{}", chatCompletion);
            ChatMessage message = chatCompletion.getData().getChoices().get(0).getMessage();
            log.info("message--------------->{}", message);
            return message.getContent().toString();
        } else {
            log.info("message--------------->{}", chatCompletion.getMsg());
        }

        return null;
    }

    public DemoTest(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("你是一个乐于助人的助手，回答尽量简洁明了。")
                .build();
    }

    @RequestMapping(method = RequestMethod.GET, value = "demo2")
    public String demo2(String message) {
        return chatClient.prompt().user(message).call().content();
    }
}
