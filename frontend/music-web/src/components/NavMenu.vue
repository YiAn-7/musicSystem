<!--
  组件说明：菜单导航组件
  代码说明：Element Plus 的Menu菜单组件，具体使用请参见：https://element-plus.gitee.io/zh-CN/component/menu.html
  使用范围：全站使用
-->
<template>
  <el-affix :offset="0">
    <el-menu
      :default-active="$route.path"
      class="el-menu-demo"
      mode="horizontal"
      :router="true"
    >
      <el-menu-item index="/">推荐</el-menu-item>
      <el-menu-item index="/singer">歌手</el-menu-item>
      <el-menu-item index="/rank">排行</el-menu-item>
      <el-menu-item index="/songlist">歌单</el-menu-item>
      <el-menu-item index="/mine">我的</el-menu-item>
      <i class="el-icon-search search" @click="toSearch"></i>
    </el-menu>
  </el-affix>
</template>

<script>
export default {
  name: "NavMenu",
  methods: {
    toSearch() {
      this.$router.push({
        path: "/search",
      });
    },
  },
};
</script>

<style lang="less" scoped>
.search {
  font-size: 18px;
  margin: 21px 0 10px 15px;
}
</style>
