<template>
	<view>
		<view class="box">
			<image :src="coentent" style="width: 100%;" mode="widthFix" @click="saveImg(coentent)">
			</image>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				coentent: ''
			}
		},
		onLoad(option) {
			if (option.title) {
				uni.setNavigationBarTitle({
					title: option.title
				})
			}
			// /合伙人招募图	845
			this.$Request.getT('/app/common/type/845').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						this.coentent = res.data.value
					}
				}
			});
		},
		onShow() {

		},
		methods: {
			// 查看图片
			saveImg(photoImg) {
				let imgsArray = [];
				imgsArray[0] = photoImg;
				uni.previewImage({
					current: 0,
					urls: imgsArray
				});
			}
		}
	}
</script>

<style lang="scss">
	.box {
		// width: 100%;
		// margin: 30rpx;

	}
</style>