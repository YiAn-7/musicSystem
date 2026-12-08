package com.qst.music.controller;

import com.qst.domain.entity.Mess;
import com.qst.music.service.MusicService;
import com.qst.music.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/music")
public class MusicController {
    @Autowired
    MusicService musicService;

    @Autowired
    UserService userService;

    @GetMapping("/Recommend")
    public Mess getRecommend(){
        return musicService.Recommend();
    }

    @GetMapping("/RecommendList")
    public Mess getRecommendList(String param){
        return musicService.getRecommendList(param);
    }

    @GetMapping("/search")
    public Mess search(String keyword){
        return musicService.search(keyword);
    }

    @GetMapping("/detail")
    public Mess getOne(@RequestParam Integer musicId, @RequestHeader(value = "id",required = false)Integer id){
        return musicService.getMusic(musicId,id);
    }
    @GetMapping("/getRecommendSinger")
    public Mess getRecommendSinger(){
        return userService.RecommendSinger();
    }

    @GetMapping("/singerDetails")
    public Mess singerDetails(Integer id){
        return userService.singerDetails(id);
    }
}
