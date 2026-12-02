<template name="Head">
	<view class="head">
		<view class="head_box" :style="{background:bgColor}" v-for="(item,index) in list" :key="item.id"
			v-if="item.gg != true">
			<view v-if="current==66" style="background: #F2F2F2;height: 20rpx;width: 100%;"></view>
			<view class="flex align-center padding-lr-sm" :class="current==66?'padding-top':''">
				<view class="head_img" @tap.stop="clickItem(1,index)">
					<image :src="item.imageUrl ? item.imageUrl : '/static/logo.png'" mode="aspectFill"></image>
				</view>
				<view class="flex  justify-between" style="width: 100%;" @tap.stop="clickItem(0,index)">
					<view class="flex-sub margin-left-sm">
						<view class="head_name">
							{{item.nickName}}
							<view class="womanbox " v-if="item.sex==2">
								<image src="../static/images/jiaoyou/whitewoman.png" mode="widthFix">
									<view v-if="item.age">{{item.age}}</view>
							</view>
							<view class="manbox " v-if="item.sex==1">
								<image src="../static/images/jiaoyou/whiteman.png" mode="widthFix">
									<view v-if="item.age">{{item.age}}</view>
							</view>
						</view>
						<view class="head_data">{{item.createTime}}</view>
					</view>
					<!-- followCount 1关注  0 没关注 -->
					<view v-if="item.status==2&&item.userId!=userId &&item.followCount==0"
						@tap.stop="clickItem(2,index)">
						<view v-if="item.followCount==0" class="guanzhu">{{$t('dt.gz')}}</view>
						<view v-if="item.followCount==1" class="guanzhu">{{$t('dt.qxgz')}}</view>
					</view>
					<view v-if="item.status==2&&item.userId!=userId &&item.followCount==1"
						@tap.stop="clickItem(13,index)">
						<view class="guanzhu">{{$t('dt.sxt')}}</view>
					</view>

				
					<view class="flex" v-if="className">
						<view v-if="item.status == 1||item.status == 3"
							style="height: fit-content;font-size: 24upx;padding: 10rpx 20rpx;background-color: #E6E6E6;color: #A3A3A3;border-radius: 24rpx;"
							@click.stop="clickItem(5,index)">
							{{$t('dt.editor')}}
						</view>
						<view class="flex" v-if="className"
							style="margin-left: 20rpx;height: fit-content;font-size: 24upx;padding: 10rpx 20rpx;background-color: #E6E6E6;color: #A3A3A3;border-radius: 24rpx;"
							@click.stop="clickItem(4,index)">
							{{$t('dt.delete')}}
						</view>
					</view>
				</view>
			</view>
			<view class="head_left  padding-lr-sm " :class="current==66?'padding-bottom':''">
				<view class="head_conten" v-if="item.content" @tap.stop="clickItem(0,index)">
					<text>{{item.content}}</text>
				</view>

				<!-- #ifndef APP -->
				<view v-if="item.img.length==0&&item.videoUrl" class=" margin-top-sm">
					<video :src="item.videoUrl" style="width: 100%;height: 320rpx;border-radius: 15rpx;"
						@play.stop.prevent="play"></video>
				</view>
				<!-- #endif -->
				<!-- #ifdef APP -->
				<view v-if="item.img.length==0&&item.videoUrl" class=" margin-top-sm">
					<image
						src="https://shegnqx.oss-cn-beijing.aliyuncs.com/20240424/94cc53304d6f469b9bbaff215e002093.png"
						style="width: 100%;height: 320rpx;border-radius: 15rpx;"></image>
				</view>
				<!-- #endif -->

				<view class="head_image" :style="item.img>=3?'justify-content: space-between;':''">
					<view v-for="(imgs,indimg) in item.img" :key="indimg" :style="indimg==2?'position: relative;':''"
						@tap.stop="clickItem(7,index,indimg)">
						<image :src="imgs" mode="aspectFill" class="img" :style="item.img>=3?'':'margin-right:15rpx;'">
						</image>
						<view class="imgbox" v-if="indimg==2&&item.imgleng&&item.imgleng.length-item.img.length>0">
							<u-icon name="photo" color="#FFFFFF"></u-icon>
							+{{item.imgleng.length-item.img.length}}
						</view>
					</view>
				</view>
				<view class="flex align-center " :class="item.circleName?'justify-between':''">
					<view class=" margin-top-sm flex align-center" style="color: #FE6D70;" v-if="item.address"
						@click="openMap(item)">
						<image src="../static/images/jiaoyou/dtadd.png" style="width: 22rpx;height: 28rpx;"></image>
						<view class="margin-left-xs text-26 text-cut" style="width: 400rpx;color: #FE6D70;">
							{{item.address}}
						</view>
					</view>
				</view>

				<!-- 分享 评论 点赞  -->
				<view class="user_mk" @tap.stop="clickItem(0,index)">
					<view class="mk " @tap.stop="clickItem(3,index)">
						<view class="mk_nums">{{item.browseCount}}{{$t('dt.browse')}}</view>
					</view>

					<view class="mk justify-center" @tap.stop="clickItem(3,index)">
						<view class="mk_image ">
							<image src="../static/images/msg/zans.png" v-if="item.goodTalkByUserCount != 1"></image>
							<image src="../static/images/msg/zana.png" v-if="item.goodTalkByUserCount == 1"></image>
						</view>
						<view class="mk_num">{{$t('dt.zan')}}</view>
					</view>

					<view class="mk justify-end" @tap.stop="clickItem(0,index)">
						<view class="mk_image">
							<image src="../static/images/msg/msgs.png"></image>
						</view>
						<view class="mk_num">{{$t('dt.review')}}</view>
					</view>
				</view>

				<view class="padding-left-sm" style="color: red;" v-if="item.status==3&&item.auditContent">
					{{$t('dt.refusal')}}：{{item.auditContent}}
				</view>
			</view>


		</view>
		<view class="home-list-items" @tap.stop="clickItem(99,item)" v-else>
			<image mode="aspectFill"
				:src="item.imageUrl ? item.imageUrl : 'https://thirdwx.qlogo.cn/mmopen/vi_32/Q0j4TwGTfTJBRaH7h6tspibu1DpK27Jia5UwJZmq3DViaU55vJLctJX9koGA4BcSTmghhN1opRTaMCEYAOaQicQfibQ/132'">
			</image>
		</view>
	</view>
</template>

<script>
	export default {
		props: {
			//背景颜色
			bgColor: {
				type: String,
				default: '#ffffff'
			},
			list: {
				type: Array,
				default: []
			},
			className: {
				type: Boolean,
				default: false
			},
			current: {
				type: Number,
				default: ''
			}

		},
		data() {
			return {
				userId: uni.getStorageSync('userId'),
				erweima: uni.getStorageSync('erweima') ? uni.getStorageSync('erweima') : '否'
			}
		},
		methods: {
			play(e) {
				console.log(e)
			},
			//转换日期格式
			formatDate(dateString) {
				// 确保输入的字符串是日期格式
				const regex = /^(\d{4})-(\d{2})-(\d{2}) (\d{2}):(\d{2}):(\d{2})$/;
				const match = dateString.match(regex);

				if (match) {
					// 返回去掉年的日期格式
					return `${match[2]}-${match[3]} ${match[4]}:${match[5]}:00`;
				} else {
					return "Invalid date format";
				}
			},
			clickItemss() {
				console.log
			},
			//拉起地图导航
			openMap(item) {
				uni.openLocation({
					latitude: Number(item.latitude),
					longitude: Number(item.longitude),
					name: item.address,
					address: item.province + '' + item.city + '' + item.district + '' + item.address
				})
			},
			clickItem(index, item, ind) {
				this.$emit('click', {
					index: index,
					id: item,
					ind: ind
				});
			}
		}
	}
</script>

<style lang="less">
	.head {
		width: 100%;
		color: #FFFFFF;
		/* padding-bottom: 100rpx; */
	}

	button::after {
		border: none;
		background-color: none;
	}

	button {
		display: flex;
		align-items: center;
		position: relative;
		display: block;
		margin-left: auto;
		margin-right: auto;
		padding-left: 0px;
		padding-right: 0px;
		box-sizing: border-box;
		text-decoration: none;
		line-height: 96rpx;
		overflow: hidden;
		color: #FFFFFF;
		/* background-color: #fff; */
		background-color: rgba(255, 255, 255, 0) !important;
		font-size: 28rpx;
		width: 100%;
		height: 100%;
		color: #21FD91;
	}

	.head_box {
		/* background: #FFFFFF; */
		padding-top: 5rpx;
		border-radius: 24rpx;
		margin: 20rpx 30rpx;
		padding: 30rpx 0;


		.head_img image {
			width: 90rpx;
			height: 90rpx;
			border-radius: 100rpx;
		}

		.head_data {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 24rpx;
			color: #999999;
		}

		.head_name {
			color: #000000;
			font-size: 28rpx;
			font-weight: bold;
			display: flex;
			align-items: center;
		}

		.womanbox {
			background: #FC2E54;
			color: #FFFFFF;
			border-radius: 10rpx;
			font-family: Microsoft YaHei;
			font-weight: 400;
			font-size: 22rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			margin-left: 6rpx;
			// height: 38rpx;
			padding: 0 10rpx;

			image {
				width:18rpx;
				height: 17rpx;
				margin-right: 4rpx;
			}

		}

		.manbox {
			background: #38CAFF;
			color: #FFFFFF;
			border-radius: 10rpx;
			font-family: Microsoft YaHei;
			font-weight: 400;
			font-size: 22rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			margin-left: 6rpx;
			// height: 38rpx;
			padding: 0 10rpx;

			image {
				width:18rpx;
				height: 17rpx;
				margin-right: 4rpx;
			}
		}

		.lael {
			background: linear-gradient(90deg, #CCE6FF 0%, #7EBEFC 100%);
			border-radius: 35rpx;
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 22rpx;
			color: #FFFFFF;
			display: flex;
			align-items: center;
			justify-content: center;
			margin-left: 10rpx;
			padding: 4rpx 10rpx;
		}



		.guanzhu {
			border-radius: 55rpx;
			border: 1px solid #FF7CA2;
			font-family: Microsoft YaHei;
			font-weight: 400;
			color: #FF7CA2;
			padding: 4rpx 20rpx;
			font-size: 24rpx;
		}

		.head_conten {
			letter-spacing: 2rpx;
			font-size: 28rpx;
			margin-top: 30rpx;
			color: #000000;
		}

		.head_image {
			margin-top: 20rpx;
			display: flex;
			align-items: center;


			.img {
				width: 210rpx;
				height: 180rpx;
				border-radius: 15rpx;
			}

			.imgbox {
				position: absolute;
				bottom: 20rpx;
				right: 20rpx;
				z-index: 9;
				background: rgba(0, 0, 0, 0.5);
				// background: red;
				font-family: Microsoft YaHei;
				font-weight: 400;
				font-size: 24rpx;
				color: #FFFFFF;
				display: flex;
				align-items: center;
				justify-content: center;
				padding: 2rpx 10rpx;
				border-radius: 12rpx;
			}
		}

	}




	/* 分享 评论 点赞 */
	.user_mk {
		display: flex;
		margin-top: 20rpx;
		justify-content: space-between;

	}

	.mk {
		// flex: 1;
		display: flex;
		align-items: center;
	}


	.mk_image {
		width: 40rpx;
		height: 40rpx;
		display: flex;
		align-items: center;
	}

	.mk_image image {
		width: 38rpx;
		height: 38rpx;
	}

	.mk_num {
		font-family: PingFang SC;
		font-weight: 500;
		font-size: 24rpx;
		color: #1C1C1C;
		margin-left: 4rpx;
	}

	.mk_nums {
		font-family: PingFang SC;
		font-weight: 500;
		font-size: 24rpx;
		color: #999999;
	}

	/* 用户评论 */
	.user_pl {
		width: 100%;
		margin-top: 20rpx;
	}

	.pl_name {
		font-size: 24rpx;
		font-family: PingFang SC Bold, PingFang SC Bold-Bold;
		font-weight: 700;
		text-align: left;
		color: #999999;
		line-height: 32rpx;
	}

	.pl {
		width: 90%;
		margin: 0 auto;
		display: flex;
		justify-content: left;
		align-items: center;
		height: 50rpx;
		font-size: 24rpx;
		color: #999999;
	}

	.gengduo {
		height: 80rpx;
		display: flex;
		justify-content: center;
		align-items: center;
		font-size: 20rpx;
		color: #999999;
		letter-spacing: 2rpx;
	}

	.gengduo image {
		width: 16rpx;
		height: 10rpx;
	}

	.home-list-items {
		// margin-top: 30rpx;
		position: relative;
		// width: 100%;
		border-radius: 15rpx;
		margin: 20rpx 30rpx;

		image {
			width: 690rpx;
			height: 200rpx;
			border-radius: 24rpx;
		}
	}
</style>