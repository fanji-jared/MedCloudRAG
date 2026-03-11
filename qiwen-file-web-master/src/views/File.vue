<template>
	<div class="file-wrapper" @dragenter="showUploadMask">
		<Watermark 
			:show="showWatermark"
			:userId="userInfo?.userId"
			:username="userInfo?.realName || userInfo?.username"
		>
			<el-container class="el-container">
				<el-aside width="auto">
					<AsideMenu></AsideMenu>
				</el-aside>
				<el-container>
					<el-main class="el-main">
						<FileList></FileList>
					</el-main>
				</el-container>
			</el-container>
		</Watermark>
	</div>
</template>

<script>
import { mapGetters } from 'vuex'
import AsideMenu from '_c/file/AsideMenu.vue'
import FileList from '_c/file/FileList.vue'
import Watermark from '_c/common/Watermark.vue'

export default {
	name: 'File',
	components: {
		AsideMenu,
		FileList,
		Watermark
	},
	computed: {
		...mapGetters(['userInfo']),
		showWatermark() {
			return this.userInfo?.disableWatermark !== true
		}
	},
  methods: {
    showUploadMask(e) {
      e.stopPropagation();
      e.preventDefault();
      console.log("showUploadMask")
      this.$store.commit("showUploadMask");
    },
  },

}
</script>

<style lang="stylus" scoped>
@import '~_a/styles/varibles.styl';
@import '~_a/styles/mixins.styl';

.file-wrapper {
  width: 100% !important;
}

.el-container {
  .el-aside {
    height: calc(100vh - 61px);
    overflow: hidden;
  }
}

.el-main {
  padding: 0px 16px !important;
  overflow: hidden;
}
</style>
