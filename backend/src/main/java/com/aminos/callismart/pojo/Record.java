package com.aminos.callismart.pojo;

import java.time.LocalDateTime;

public class Record {
    //记录的id
    private Integer id;
    //字体
    private Short font;
    //书法内容
    private String word;
    //原图
    private String eximage;
    //识别图
    private String reimage;
    //用户id
    private Integer userid;
    //上传时间
    private LocalDateTime loadtime;
    //得分
    private Double score;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Short getFont() {
        return font;
    }

    public void setFont(Short font) {
        this.font = font;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public String getEximage() {
        return eximage;
    }

    public void setEximage(String eximage) {
        this.eximage = eximage;
    }

    public String getReimage() {
        return reimage;
    }

    public void setReimage(String reimage) {
        this.reimage = reimage;
    }

    public Integer getUserid() {
        return userid;
    }

    public void setUserid(Integer userid) {
        this.userid = userid;
    }

    public LocalDateTime getLoadtime() {
        return loadtime;
    }

    public void setLoadtime(LocalDateTime loadtime) {
        this.loadtime = loadtime;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    @Override
    public String toString() {
        return "Record{" +
                "id=" + id +
                ", font=" + font +
                ", word='" + word + '\'' +
                ", eximage='" + eximage + '\'' +
                ", reimage='" + reimage + '\'' +
                ", userid=" + userid +
                ", loadtime=" + loadtime +
                ", score=" + score +
                '}';
    }
}
