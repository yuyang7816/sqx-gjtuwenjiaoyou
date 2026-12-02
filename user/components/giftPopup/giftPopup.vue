<template>
	<view>
		<u-popup :show="show" @close="close" :round="24" :closeOnClickOverlay="true" :closeable="true">
			<view class="popupbox">
				<view class="padding-top text-bold text-lg">{{giftTit}}</view>
				<view class="flex justify-between align-center" style="margin-top: 10rpx;">
					<view class="flex align-center">
						{{$t('bi.ye')}}:
						<view class="margin-left-xs text-lg text-bold">{{money}}</view>
						<image src="../../static/images/index/jinbi.png"
							style="width: 35rpx;height: 35rpx;margin-left: 10rpx;">
						</image>
					</view>
					<view class="popupbtn" @click="clickItem(1,'')">{{$t('pal.qcz')}}</view>
				</view>
				<!-- 分类轮播 -->
				<view class="category" v-if="giftList.length>0">
					<view class="boxgift">
						<swiper class="swiper" duration="300" :style="{ height: categoryHeight }"
							@change="categoryChange">
							<swiper-item v-for="(nav, index5) in giftList" :key="index5">
								<view class="category-list">
									<view class="popbox" v-for="(item,ind) in nav" :key="ind" @click="clickItem(2,item)"
										:class="TabCurr == item.giftId?'active':''">
										<image mode="widthFix" :src="item.giftImg"
											style="height: 100upx;width: 100upx;margin-top: 15rpx;">
										</image>
										<view v-if="TabCurr != item.giftId" class="name">{{ item.giftName }}</view>
										<view :class="TabCurr == item.giftId?'jinbi':'jinbis'">
											<text>{{item.giftMoney}}</text>{{$t('purse.bi')}}
										</view>
										<view v-if="TabCurr == item.giftId" class="zengsong" @click="clickItem(3,item)">
											{{$t('bi.zs')}}
										</view>
									</view>
									<view class="popbox" ></view>
									<view class="popbox" ></view>
									<view class="popbox" ></view>
								</view>
							</swiper-item>
						</swiper>
					</view>
				</view>
			</view>
		</u-popup>
	</view>
</template>

<script>
	export default {
		name: "giftPopup",
		props: {
			//弹框show
			giftShow: {
				type: Boolean,
				default: false
			},
			//礼物数据
			giftList: {
				type: [Object, Array],
				default: []
			},
			//余额
			money: {
				type: Number,
				default: '0'
			},
			//礼物组件高度
			categoryHeight: {
				type: String,
				default: '0'
			},
			//选择礼物index
			TabCurr: {
				type: Number,
				default: '0'
			},
			//礼物标题
			giftTit:{
				type: String,
				default: '0'
			}
		},
		data() {
			return {
				show: false
			};
		},
		created() {
			this.show = this.giftShow
		},
		methods: {
			categoryChange(e){
				console.log(e)
			},
			clickItem(index, item) {
				this.$emit('click', {
					index: index,
					item: item
				});
			},
			close(){
				this.$emit('close', '');
			}
		}
	}
</script>

<style lang="scss" >
	.popupbox {
		// background: #272947;
		padding: 0upx 30upx;
		color: #333333;

		.popupbtn {
			background: #FE6D70;
			color: #FFFFFF;
			border-radius: 55upx;
			padding: 15upx 45upx;
			/* margin-top: 40upx; */
		}

		.category {
			width: 100%;
			margin-top: 30rpx;

			.boxgift {
				width: 100%;
				border-radius: 20upx;
				// background-color: #ffffff;

				.dots {
					display: flex;
					justify-content: center;
					height: 15upx;
					width: 100%;

					view {
						width: 30upx;
						height: 5upx;
						background-color: rgba(0, 0, 0, 0.2);

						&.active {
							background-color: #ff570a;
						}
					}
				}

				.swiper {
					width: 100%;

					.uni-swiper-dot {
						width: 20upx;
					}

					.category-list {
						width: 100%;
						height: auto;
						display: flex;
						// justify-content: flex-start;
						justify-content: space-between;

						flex-flow: wrap;

						.active {
							background:#FFF2F2 !important;
							border-radius: 20upx;
							border: 1px solid #FE6D70;

						}

						.popbox {
							/* width: 25%; */
							width: 170rpx;
							height: 221rpx;
							text-align: center;

							.name {
								font-size: 28rpx;
								font-family: PingFang SC;
							}



							.jinbi {
								font-family: PingFang SC;
								font-size: 24rpx;
								color: #FE6D70;
								padding-bottom: 8rpx;

								text {
									font-size: 32rpx;
									font-weight: bold;
								}
							}

							.jinbis {
								font-size: 28rpx;
								line-height: 56rpx;
								padding-top: 10rpx;
								color: #FE6D70;
							}

							.zengsong {
								width: 100%;
								height: 56rpx;
								background:#FE6D70;
								border-radius: 0px 0px 20upx 20upx;
								padding: 10upx 0;

								// margin: 24rpx 0px;
								color: #fff;
							}
						}

					}
				}
			}
		}
	}
</style>