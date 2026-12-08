package com.qst.upload.util;

public class CheckUtil {
    private static String extension(String filename) {
        if(filename==null || filename.lastIndexOf('.')<0) return "";
        return filename.substring(filename.lastIndexOf('.')).toLowerCase(java.util.Locale.ROOT);
    }

    public static Boolean isImage(String filename){
        String type=extension(filename);
        return type.equals(".jpg")||type.equals(".jpeg")||type.equals(".png")||type.equals(".gif");
    }
    public static Boolean isLyric(String filename){
        String type=extension(filename);
        return type.equals(".lrc")||type.equals(".LRC");
    }
    public static Boolean isMusic(String filename){
        String type=extension(filename);
        return type.equals(".mp3")||type.equals(".wma")||type.equals(".wav")||type.equals(".ogg");
    }
}
