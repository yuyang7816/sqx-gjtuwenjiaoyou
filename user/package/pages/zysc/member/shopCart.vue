<template>
	<view class="myTask">
		<!-- #ifndef H5 -->
		<view
			style="width: 100%;height: 100upx;position: fixed;bottom: 0;background: #FFFFFF;z-index: 10;display: flex;align-items: center;"
			v-if="newsList.length > 0">
		<!-- #endif -->
			<!-- #ifdef H5 -->
			<view
				style="width: 100%;height: 100upx;position: fixed;bottom:0rpx;background: #FFFFFF;z-index: 10;display: flex;align-items: center;"
				v-if="newsList.length > 0">
			<!-- #endif -->
				<view v-if="!CheckshowDelete" style="width: 75%;text-align: right;font-size: 24upx;font-size: 24rpx;">
					商品合计: <text style="font-size: 26upx;color: #333333;">￥</text><text
						style="font-size: 38upx;color: #333333;font-family: PingFang SC;font-weight: 500;">
						{{MaxMoney | formatPrice}}</text></view>
				<view v-if="!CheckshowDelete" class="shopCartUnsetBtn margin-left" @tap='goCheckMoney()'>
					结算({{CheckMaxnumber}})
				</view>
				<view v-if="CheckshowDelete" style="margin-top: 30upx;width: 45%;text-align: right;font-size: 24upx;">
				</view>
			</view>
			<view style="margin: 20rpx 0rpx 200rpx" v-if="newsList.length > 0">
				<view>
					<view class="margin"
						style="background: #FFFFFF;height: max-content;border-radius: 16rpx;margin-top: 20rpx;"
						v-for="(item,index) in newsList" :key='index'>
						<!-- <view style="padding: 10rpx;text-align: left;margin-left: 80rpx;"></view> -->

						<view style="display: flex;padding: 20upx 10upx;" @tap='goOrderDetail(item.goodsId)'>

							<view class="flex align-center justify-center padding-left-xs">
								<u-checkbox-group v-model="item.checkState" shape="circle" size="25"
									@change="changeitem(index)">
									<u-checkbox activeColor="#333333" inactiveColor="#999999">
									</u-checkbox>
								</u-checkbox-group>

							</view>
							<!-- <checkbox @click.stop="changeitem(index)" value="item"
								:checked="checkSelectList[index].checkState"
								style="width: 50upx;margin-top: 70upx;margin-left: 10upx;border-color :#FFFFFF" /> -->
							<image :src="item.goods.coverImg" style="width:190rpx;height: 190rpx;margin-left: 20upx;border-radius: 12rpx;">
							</image>
							<view style="margin-left: 20upx;width: 55%;">
								<view class="cart_name">
									{{item.goods.title}}
								</view>
								<view style="display: flex;" v-if="item.sku && item.sku.detailJson">
									<view class="carttype">
										{{item.sku.detailJson}}
										<image src="../../static/icon_down.png" style="width: 25rpx;height: 25rpx;">
										</image>
									</view>
								</view>
								<view
									:style="item.sku && item.sku.detailJson ? 'display: flex;margin-top: 50rpx;': 'display: flex;margin-top: 100rpx;'">
									<view class="cart_price">
										<text style="font-size: 18upx;margin-right: 6rpx;">¥</text> {{item.goods.price}}
									</view>
									<view style="width:200upx;display: flex;border-radius: 5upx;align-items: center;"
										v-if="item.sku">
										<view class="cart_jian" @click.stop="jian(item.number,index)">-</view>
										<view style="width: 80upx;text-align: center;font-size: 36rpx;color: #333333;">
											{{item.number}}
										</view>
										<view class="cart_jia" @click.stop="jia(item.number,index)">+</view>
									</view>
								</view>
							</view>
						</view>
					</view>
				</view>
				<!-- 悬浮上拉 -->
				<view class="scroll_top" @tap="topScrollTap" v-bind:class="[scrollTop ? 'active' : '', '']"
					style="bottom: 100px;"><text class="iconfont icon-shangla"></text></view>
			</view>
			<!-- 加载更多提示 -->
			<view v-if="newsList.length === 0" style="height: 500upx;text-align: center;">
				<image src="https://api.shengqianxiong.com.cn/img/20201116/3c850786ac1b45be9cc2457f1c00116c.png"
					style="width: 400upx;height: 300upx;margin-top: 100upx;"></image>
				<view style="margin-top: 50upx;">购物车空空如也,请先去添加商品吧</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				TopHeight: 0,
				page: 0,
				state: 0,
				Maxnumber: 10,
				isExpress: 0,
				size: 10,
				background: '#FFFFFF',
				MaxMoney: 0,
				isEnable: '否',
				CheckMaxnumber: 0,
				newsList: [],
				homegoodsList: [],
				checkSelectList: [],
				loadingType: 0,
				relation: false,
				checkSelectState: false,
				shopcart: 'https://api.shengqianxiong.com.cn/app-image/shopcart.png',
				type: 1,
				CheckshowDelete: false,
				number: 1,
				scrollTop: false,
				contentText: {
					contentdown: '上拉显示更多',
					contentrefresh: '正在加载...',
					contentnomore: '没有更多数据了'
				}
			}
		},
		onLoad() {
			uni.getSystemInfo({
				success: (res) => {
					let height = res.windowHeight - uni.upx2px(100) // 视口高度-顶部导航高度
					// console.log('height___:' + height)
					this.TopHeight = height - 16 // A容器的高度
				}
			});
		},
		onShow() {
			let a = this.$queue.getData('isEnable');
			if (a === '是') {
				let b = this.$queue.getData('isLieBiaoEnable');
				if (b) {
					this.isEnable = b;
				} else {
					this.isEnable = a;
				}
			} else {
				this.isEnable = a;
			}
			let userId = this.$queue.getData('userId');
			this.MaxMoney = 0;
			this.CheckMaxnumber = 0;
			this.page = 0;
			this.getHomeGoods();
			if (userId) {
				this.getSelectOrderList('');
			}

			let relation_id = this.$queue.getData('relation_id');
			if (relation_id) {
				this.relation = true;
			} else {
				this.relation = false;
			}
		},
		filters: {
			formatPrice(data) {
				if (typeof(data) === "number") {
					return parseFloat(data).toFixed(2);
				}
				return 0.00;
			}
		},
		onNavigationBarButtonTap() {
			this.CheckshowDelete = true;
		},
		methods: {
			goDetail(id) {
				uni.navigateTo({
					url: '../index/commoditydetail?ordersId=' + id
				});
			},
			QuanXuan() {
				if (this.checkSelectState) {
					this.checkSelectState = false;
				} else {
					this.checkSelectState = true;
				}
				this.MaxMoney = 0;
				for (var i = 0; i < this.checkSelectList.length; i++) {
					if (this.checkSelectState) {
						this.CheckMaxnumber = i + 1;
						this.checkSelectList[i].checkState = true;
						this.MaxMoney = parseFloat(this.MaxMoney + this.newsList[i].goods.memberPrice);
					} else {
						this.MaxMoney = 0;
						this.CheckMaxnumber = 0;
						this.checkSelectList[i].checkState = false;
					}
				}

			},
			jian(number, index) {
				// console.log(number, index)

				if (number != 1) {
					let _number = parseInt(number) - 1;
					this.newsList[index].number = _number;
					this.getnum(_number, this.newsList[index].id)
					this.newsList[index].goods.memberPrice = parseFloat(this.newsList[index].goods.memberPrice - this
						.newsList[index]
						.goods
						.price).toFixed(2);
					if (this.checkSelectList[index].checkState) {
						this.MaxMoney = parseFloat(this.MaxMoney - this.newsList[index].goods.price);
					}

				} else {
					uni.showModal({
						title: '温馨提示',
						content: '确认不要了吗？',
						showCancel: true,
						cancelText: '取消',
						confirmText: '确认',
						success: res => {
							if (res.confirm) {
								this.goDelete(this.newsList[index].id);
							}
						}
					});
				}
			},
			jia(number1, index) {
				// console.log(number1, index)
				let number = number1 + 1;
				this.getnum(number, this.newsList[index].id)
				if (parseFloat(number) <= parseFloat(this.newsList[index].sku.stock)) {
					this.newsList[index].number = number;

					this.newsList[index].goods.memberPrice = parseFloat(this.newsList[index].goods.price * number).toFixed(
						2);
					if (this.checkSelectList[index].checkState) {
						this.MaxMoney = parseFloat(this.MaxMoney + parseFloat(this.newsList[index].goods.price));
					}
				} else {
					this.$queue.showToast('商品只能买这么多了');
				}
			},
			getnum(num, id) {
				this.$Request.getT('/app/selfCart/changeNumber?id=' + id + '&number=' + num).then(res => {
					if (res.status === 0) {
						this.page = 0
						this.getSelectOrderList('');
					}
				});
			},
			changeitem(index) {
				console.log(index)
				var test = false;
				test = this.checkSelectList[index].checkState;
				console.log(this.checkSelectList[index].checkState, test)
				if (test) {
					this.checkSelectList[index].checkState = false;
					this.MaxMoney = parseFloat(parseFloat(this.MaxMoney) - parseFloat(this.newsList[index].goods
						.memberPrice));
					this.CheckMaxnumber = this.CheckMaxnumber - 1;
				} else {
					this.checkSelectList[index].checkState = true;
					this.MaxMoney = parseFloat(parseFloat(this.MaxMoney) + parseFloat(this.newsList[index].goods
						.memberPrice));
					// this.MaxMoney = parseFloat(this.MaxMoney + this.newsList[index].goods.memberPrice);
					this.CheckMaxnumber = this.CheckMaxnumber + 1;
				}

			},
			goCheckMoney() {
				var state = false;
				var datas = [];
				var ids = '';
				var youfei = 0;
				for (var i = 0; i < this.checkSelectList.length; i++) {
					this.newsList[i].goods.brand = '请选择优惠券信息';
					this.newsList[i].goods.brandId = '';
					this.newsList[i].goods.descrition = '';
					this.newsList[i].goods.postagePrice = this.newsList[i].goods.postagePrice ? this.newsList[i].goods
						.postagePrice : 0;
					this.newsList[i].goods.buyReason = this.newsList[i].goods.memberPrice;
					if (this.checkSelectList[i].checkState == true) {
						state = true;
						youfei = youfei + parseFloat(this.newsList[i].goods.postagePrice);
						if (ids == '') {
							ids = this.newsList[i].id;
						} else {
							ids = ids + ',' + this.newsList[i].id;
						}
						datas.push(this.newsList[i]);
					} else {
						if (!state) {
							state = false;
						}
					}
				}
				if (state) {
					this.checkSelectState = false;
					var money = this.MaxMoney;
					this.MaxMoney = 0;
					this.page = 0;
					// this.CheckMaxnumber = 0;
					this.$queue.setData("shopCartOrderList", datas);
					uni.navigateTo({
						url: './shopCartOrder?money=' + money + '&ids=' + ids + '&youfei=' + youfei
					});
				} else {
					this.$queue.showToast('请选择商品');
				}
			},
			goDelete(ids) {
				this.$Request.getT('/app/selfCart/deleteAll?ids=' + ids).then(res => {
					if (res.status === 0) {
						this.$queue.showToast('删除成功!');
						this.checkSelectState = false;
						this.MaxMoney = 0;
						this.CheckMaxnumber = 0;
						this.page = 0;
						setTimeout(() => {
							this.getSelectOrderList('');
						}, 1000);
					}
				});
			},
			goOrderDetail(id) {
				uni.navigateTo({
					url: '../index/commoditydetail?ordersId=' + id
				});
			},
			getSelectOrderList(type) {
				let userId = this.$queue.getData('userId');
				this.$Request.getT('/app/selfCart/list?page=0&size=200&userId=' + userId).then(res => {
					if (res.status === 0) {
						this.newsList = [];
						this.checkSelectList = [];
						if (res.data.totalElements > 0) {
							uni.setTabBarBadge({
								index: 2,
								text: '' + res.data.totalElements
							})
						} else {
							uni.removeTabBarBadge({
								index: 2
							})
						}
						res.data.content.forEach(d => {
							if (d.goods) {
								if (d.goods.status == 1) { //status ==1 正常 2 下架
									if (d.sku) {
										if (this.relation) {
											d.goods.memberPrice = d.sku.memberPrice;
										} else {
											d.goods.memberPrice = d.sku.skuPrice;
										}
									} else {
										if (this.relation) {
											d.goods.memberPrice = d.goods.memberPrice;
										} else {
											d.goods.memberPrice = d.goods.price;
										}
									}
									d.checkState = false
									d.goods.price = d.goods.memberPrice; //将price更改为商品的单价
									d.goods.memberPrice = d.goods.memberPrice * d
										.number //memberPrice中存储的是商品加了数量的价格
									this.newsList.push(d);

									let data = {};
									data.checkState = false;
									this.checkSelectList.push(data);
								} else {
									this.$Request.getT('/app/selfCart/deleteAll?ids=' + d.id).then(res => {
										if (res.status === 0) {

										}
									});
								}
							}
						});
						console.log(this.checkSelectList)
					}
				});
			},
			getHomeGoods(type) {
				this.loadingType = 1;
				uni.showLoading({
					title: '加载中...'
				});
				this.$Request.getT('/app/goodss/homeGoods?page=' + this.page + '&size=' + this.size).then(res => {
					if (res.status === 0) {
						if (this.page == 0) {
							this.homegoodsList = [];
						}
						let grade = this.$queue.getData('grade');
						res.data.content.forEach(d => {
							d.descrition = '';
							if (d.commissionPrice != 0) {
								if (grade) {
									if (this.relation) {
										d.descrition = ((parseFloat(d.memberPrice) * parseFloat(d
											.commissionPrice)) * parseFloat(grade)).toFixed(
											2);
									} else {
										d.descrition = ((parseFloat(d.price) * parseFloat(d
											.commissionPrice)) * parseFloat(grade)).toFixed(2);
									}
								} else {
									if (this.relation) {
										d.descrition = ((parseFloat(d.memberPrice) * parseFloat(d
												.commissionPrice)) * parseFloat(this.$queue
												.minMoney()))
											.toFixed(2);
									} else {
										d.descrition = ((parseFloat(d.price) * parseFloat(d
												.commissionPrice)) * parseFloat(this.$queue
												.minMoney()))
											.toFixed(2);
									}
								}
							}
							d.sales = d.sales > 10000 ? (d.sales / 10000).toFixed(1) + '万' : d.sales;
							this.homegoodsList.push(d);
						});
						if (res.data.content.length === this.size) {
							this.loadingType = 0;
						} else {
							this.loadingType = 3;
						}
					} else {
						this.loadingType = 2;
					}
					uni.hideLoading();
					if (type === 'Refresh') {
						uni.stopPullDownRefresh(); // 停止刷新
					}
				});
			},
			topScrollTap: function() {
				uni.pageScrollTo({
					scrollTop: 120,
					duration: 300
				});
			}
		},
		onPageScroll: function(e) {
			this.scrollTop = e.scrollTop > 200;
		},
		onReachBottom: function() {
			this.page = this.page + 1;
			// this.getHomeGoods('');
		},
		onPullDownRefresh: function() {
			this.page = 0;
			// this.getHomeGoods('Refresh');
		}
	}
</script>

<style>
	@import '../../static/css/index.css';

	page {
		background: #F2F2F7;
	}

	/* .myTask>>>uni-checkbox:not([disabled]) .uni-checkbox-input:hover {
		border-color: #333333 !important;
		width: 52upx !important;
		height: 52upx !important;
		display: block;
	}

	.myTask>>>uni-checkbox .uni-checkbox-input.uni-checkbox-input-checked {
		width: 52upx !important;
		height: 52upx !important;
	} */

	/* uni-checkbox::before {
		position: absolute;
		color: #333333 !important;
	} */

	.view_button {
		margin: 15upx 20upx 10upx 30upx;
		line-height: 55upx;
		font-size: 24upx;
		color: #333333;
		width: 150upx;
		height: 55upx;
		box-shadow: rgba(183, 183, 183, 0.3) 1px 1px 10px 1px;
		border-radius: 100upx;
		border: 1upx solid #bababa;
	}

	.indexr {
		color: #333333;
		background: #A4FFD2;
		font-size: 22upx;
		padding-left: 12upx;
		display: inline-block;
		padding-right: 13upx;
		border-radius: 8upx;
		margin-right: 8upx;
		padding-top: 2upx;
		padding-bottom: 2upx;
		line-height: 34upx;
	}


	.limapboxqing2 {

		font-size: 28upx;
		color: #333333;
		overflow: hidden;
		text-overflow: ellipsis;
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
	}

	.tui-tabs {
		flex: 1;
		flex-direction: column;
		overflow: hidden;
		background-color: #fafafa;
		/* #ifdef MP-ALIPAY || MP-BAIDU */
		height: 100vh;
		/* #endif */
	}

	.tui-scroll-h1 {
		width: 750rpx;
		height: 80rpx;
		background-color: #ffffff;
		flex-direction: row;
		/* #ifndef APP-PLUS */
		white-space: nowrap;
		/* #endif */
		/* #ifdef H5 */
		position: fixed;
		top: 43px;
		left: 0;
		z-index: 999;
		/* #endif */
	}

	.tui-line-h {
		/* #ifdef APP-PLUS */
		height: 1rpx;
		background-color: #cccccc;
		/* #endif */
		position: relative;
	}

	/* #ifndef APP-PLUS*/
	.tui-line-h::after {
		content: '';
		position: absolute;
		border-bottom: 1rpx solid #cccccc;
		-webkit-transform: scaleY(0.5);
		transform: scaleY(0.5);
		bottom: 0;
		right: 0;
		left: 0;
	}

	/* #endif */

	.tui-tab-item {
		/* #ifndef APP-PLUS */
		display: flex;
		/* #endif */
		// flex-wrap: nowrap;
		// padding-left: 34rpx;
		// padding-right: 34rpx;
	}

	.tui-tab-item-title {
		color: #555;
		font-size: 30rpx;
		height: 80rpx;
		line-height: 80rpx;
		flex-wrap: nowrap;
		white-space: nowrap;
	}

	.tui-tab-item-title-active {
		color: #333333;
		font-size: 32upx;
		font-weight: bold;
		border-bottom-width: 6upx;
		text-align: center;
	}

	.shopCartUnsetBtn {
		/* border-radius: 50rpx; */
		/* 	width: 200upx;
		/* height: 69rpx; */
		width: 200rpx;
		height: 100rpx;
		color: #1EB05F;
		background: #333333;
		text-align: center;
		line-height: 69rpx;
		font-size: 24upx;
		/* margin-left: 20upx; */
		font-size: 28upx;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.carttype {
		font-size: 22upx;
		color: #999;
		padding: 6rpx 15rpx;
		border-radius: 5upx;
		background-color: #F2F2F2;
		display: flex;
		align-items: center;
	}

	.cart_name {
		font-size: 30upx;
		color: #000000;
		font-weight: 500;
		width: 95%;
		height: 55rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		/* display: -webkit-box; */
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 1;
	}

	.cart_price {
		font-size: 38upx;
		color: #333333;
		width: 45%;
		text-align: left;
		display: flex;
		align-items: center;
		justify-content: left;
		font-family: DIN;
		font-weight: bold;
	}

	.cart_jian {
		border: 5rpx solid #CCCCCC;
		padding: 0rpx 16rpx 5rpx 18rpx;
		color: #999999;
		text-align: center;
		font-size: 18px;
		border-radius: 50rpx;
	}

	.cart_jia {
		background: #CCCCCC;
		padding: 5rpx 16rpx;
		color: #ffffff;
		text-align: center;
		font-size: 19px;
		border-radius: 37rpx;
	}
</style>