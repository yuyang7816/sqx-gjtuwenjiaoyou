<template>
	<view class="page-box">
		<view class="centre">
			<image src="/static/images/index/empty.png"></image>
			<view class="tips">
				{{content?content:$t('empty.zwsj')}}
			</view>

		</view>
	</view>
</template>

<script>
	export default {
		props: {
			content: {
				type: String,
				default: ''
			}
		}
	}
</script>

<style lang="scss" scoped>
	.huodong {
		font-size: 32rpx;
		color: #333333;
		font-weight: 700;
		margin-top: 32upx;
	}

	.page-box {
		position: relative;
		// left: 0;
		height: 100vh;
		// background: #ffffff;
	}

	.centre {
		// background: #ffffff;
		// position: absolute;
		// left: 0;
		// top:0;
		// right: 0;
		// bottom: 0;
		margin: auto;
		height: 400rpx;
		text-align: center;

		// padding: 200rpx auto;
		font-size: 32rpx;

		image {
			width: 500rpx;
			height: 500rpx;
			// margin-bottom: 20rpx;
			margin: 120rpx auto 20rpx;
			// border: 1px dotted #000000;
		}

		.tips {
			font-size: 32rpx;
			color: #999999;
			font-weight: 700;
		}

		.btn {
			margin: 80rpx auto;
			width: 600rpx;
			border-radius: 32rpx;
			line-height: 90rpx;
			color: #ffffff;
			font-size: 34rpx;
			background: #FE6D70;
		}
	}
</style>