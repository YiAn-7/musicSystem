<!-- 框架头部 -->
<template>
  <div>
    <div class="headerContainer">
      <div class="right">
        <el-dropdown>
          <div style="cursor: pointer">
            <el-image
              :src="userInfo.imageUrl ? userInfo.imageUrl : '/image/unload.png'"
              class="headImage"
            ></el-image>
            <span>{{ userInfo.username }}</span>
          </div>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item>
              <span @click="personalSet">
                <i class="el-icon-setting"></i>
                个人设置
              </span>
            </el-dropdown-item>
            <el-dropdown-item>
              <span @click="logout">
                <i class="el-icon-switch-button"></i>
                退出登录
              </span>
            </el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
        <div style="display: inline-block" @click="toMessage">
          <el-tooltip
            effect="dark"
            :content="unReadMsgNum ? `${unReadMsgNum}条未读消息` : '无未读消息'"
            placement="bottom"
          >
            <i class="el-icon-chat-dot-round" style="font-size: 18px"></i>
          </el-tooltip>
          <el-badge
            is-dot
            type="danger"
            size="mini"
            v-if="unReadMsgNum"
            class="badge"
          >
          </el-badge>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
export default {
  inject: ["reload"],
  data() {
    return {};
  },
  computed: {
    ...mapGetters(["unReadMsgNum"]),
    userInfo() {
      return JSON.parse(localStorage.getItem("userInfo"));
    },
  },
  mounted() {
    this.$store.dispatch("message/gainUnReadMsgNum");
  },
  methods: {
    // collapse() {
    //   this.$store.commit("app/COLLAPSE_MENU");
    // },
    // 跳转到个人设置页面（菜单中有的个人设置）
    personalSet() {
      this.$router.push({
        path: "personalSetting",
      });
    },
    // 退出登录
    logout() {
      if (localStorage.getItem("token")) {
        this.$confirm("确定要退出吗？", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        })
          .then(() => {
            setTimeout(() => {
              this.reload();
            }, 500);
            localStorage.removeItem("token");
            localStorage.removeItem("userInfo");
            this.$message.warning("已退出登录");
            this.$router.push({
              path: "/login",
            });
          })
          .catch((err) => {}); // 需要添加错误捕获，否则报错
      }
    },
    // 跳转到消息通知
    toMessage() {
      this.$router.push({
        path: "messageNotice",
      });
      this.$store.dispatch("message/modifyAllMsgRead");
      setTimeout(() => {
        this.reload();
      }, 500);
    },
  },
};
</script>
<style lang="less" scoped>
.headerContainer {
  height: 50px;
  line-height: 50px;
  font-size: 20px;
  background-color: #fff;
  // box-shadow: 0px 1px 1px rgba(255, 255, 255, 0.3);
  border-bottom: 1px solid rgba(255, 255, 255, 0.3);
  .left {
    float: left;
    i {
      margin-left: 15px;
    }
  }
  .right {
    float: right;
    font-size: 14px;
    margin-right: 30px;
    .headImage {
      width: 23px;
      height: 23px;
      margin-right: 5px;
      border-radius: 50%;
      vertical-align: middle;
      border: 1px solid #43a6d8;
    }
    span {
      margin-right: 25px;
    }
    i {
      color: #43a6d8;
    }
  }
}

.badge {
  position: absolute;
  right: 27px;
  top: -7px;
}
</style>
