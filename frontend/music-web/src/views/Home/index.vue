<!-- 首页 -->
<template>
  <!--轮播组件-->
  <slider :images="sliderList" />
  <h5 style="font-size: 20px">热门歌曲推荐</h5>
  <el-row
    class="recommendList"
    v-for="(item, index) in hotMusic"
    :key="item.musicId"
    @click="selectItem(item, index)"
  >
    <el-col :span="5">
      <el-avatar :size="60" src="#">
        <img :src="item.imageUrl" :title="item.musicName" />
      </el-avatar>
    </el-col>
    <el-col :span="15">
      <p>{{ item.musicName }}</p>
      <p>{{ item.userName }}</p>
    </el-col>
  </el-row>
</template>
<script>
import slider from "../../components/Slider.vue";
import { mapActions, mapGetters } from "vuex";

export default {
  components: {
    slider,
  },
  data() {
    return {
      // 首页轮播图
      sliderList: [
               {
          name: "001",
          url: new URL("/image/swiper1.png", import.meta.url).href,
        },
        {
          name: "002",
          url: new URL("/image/swiper2.png", import.meta.url).href,
        },
        {
          name: "003",
          url: new URL("/image/swiper3.png", import.meta.url).href,
        },
        {
          name: "004",
          url: new URL("/image/swiper4.png", import.meta.url).href,
        },
        {
          name: "005",
          url: new URL("/image/swiper5.png", import.meta.url).href,
        },
        {
          name: "006",
          url: new URL("/image/swiper6.png", import.meta.url).href,
        },
      ],
    };
  },
    mounted() {
    this.$store.dispatch("gainSongListRank");
  },
    computed: {
    ...mapGetters({ recommendList: "SongListRank" }),
    hotMusic() {
      return this.recommendList.hotMusic;
    },
    },
      methods: {
    ...mapActions(["selectPlay"]),
    selectItem(item, index) {
      console.log("123")
      this.$store.dispatch("gainSongDetailByMusicId", item.musicId);
      this.selectPlay({
        list: this.hotMusic,
        index,
      });
    },
}
  
};
</script>

<style scoped>
.recommendList {
  padding: 20px 0;
  border-bottom: 1px solid #eee;
}
.recommendList:last-child {
  margin-bottom: 25px;
}
.recommendList p {
  margin: 5px;
  font-size: 20px;
}
.recommendList p:nth-child(2) {
  color: #999;
  font-size: 12px;
}
.starIcon {
  font-size: 30px;
  margin-top: 12px;
}
</style>