<template>
	<view>
		<view id="shareit" v-if="show_share">
			<image class="arrow" src="../static/jiant.png"></image>
			<view id="follow">微信内不能打开,点击右上角按钮，选择浏览器打开！</view>
		</view>
	</view>
</template>

<script>
	import config from '@/common/config'
	export default {
		data() {
			return {
				show_share: false,
			}
		},
		onLoad() {
			let ua = navigator.userAgent.toLowerCase();
			if (ua.indexOf('micromessenger') === -1) {
				window.location.href =  location.origin+'/pages/jiaoyou/index';
			} else {
				this.show_share = true
			}
		},
		onShow() {

		},
		methods: {

		}
	}
</script>

<style lang="scss">
	page {
		background: #FFFFFF;
	}

	#shareit {
		-webkit-user-select: none;
		position: fixed;
		width: 100%;
		padding-top: 200rpx;
		height: 2000px;
		background: #FFFFFF;
		// background: rgba(0, 0, 0, 0.85);
		text-align: center;
		top: 0;
		left: 0;
		z-index: 999;
	}

	#shareit img {
		max-width: 100%;
	}

	.arrow {
		width: 100rpx;
		height: 150rpx;
		position: absolute;
		right: 5%;
		top: 1%;
	}
</style>