<template>
	<view style="padding-bottom: 50upx;">
		<!-- 自定义导航栏 -->
		<u-navbar :height="44" :title="$t('purse.top-up')" :safeAreaInsetTop="true"
			:leftIconColor="!fixeds?'#FFFFFF':'red'" :titleStyle="!fixeds?'color:#FFFFFF':'color::red'"
			:bgColor="!fixeds?bgColor:bgColors" :autoBack="true">
		</u-navbar>

		<!-- 当前金币余额 -->
		<view class="headbox">
			<image src="../static/chongzhibg.png" style="width: 100%;height: 440rpx;" mode="aspectFill"></image>
			<view class="headMoney">
				<view class="tit">{{$t('purse.jinbi')}}</view>
				<view class="price">{{money}}
					<image src="../../static/images/index/jinbi.png"></image>
				</view>
				<view class="mmingxi" @click="goNav('/my/wallet/chongzhiDetail')">
					{{$t('purse.mxjl')}}
					<image src="../static/whiteback.png"></image>
				</view>
			</view>
		</view>

		<view class="conten">
			<view class="title">{{$t('purse.jbmz')}}</view>

			<view class=" flex  justify-between flex-wrap  padding-bottom" style="border-radius: 24rpx;">
				<view v-for="(item,index) in wallet" :key='index' class="flex justify-center align-center   margin-top"
					style="width: 215rpx;padding:30rpx 20rpx;background: #F5F5F5;border: 1px solid #F5F5F5;border-radius: 16rpx;"
					@click="Tabactive(index,item)" :class="tabIndex == index?'active':''">
					<view class="text-center">
						<view>
							<text style="font-size: 48rpx;">{{item.coinValue}}</text>{{$t('purse.bi')}}
						</view>
						<view style="font-size: 26rpx;color: #666666;">
							{{item.price}}{{$t('index.yuan')}}
						</view>
					</view>
				</view>
			</view>
			<view class="iputbox">
				<view class="title">{{$t('purse.other')}}</view>
				<view class="margin-left-sm flex-sub">
					<u--input :placeholder="$t('purse.plaother')" border="none" v-model="value" @change="change"
						placeholderClass="plassinput" type="number"></u--input>
				</view>
			</view>

			<view class="title margin-top-xl">{{$t('purse.paytype')}}</view>

			<view class="margin-top">
				<view class="flex align-center justify-between padding-lr margin-bottom-sm"
					v-for="(item,index) in openLists" :key='index'
					style="border: 1px solid #CCCCCC;border-radius: 24rpx;height: 100rpx;">
					<image :src="item.image" style="width: 56rpx;height: 56rpx;border-radius: 50upx;"></image>
					<view style="font-size: 30upx;color: #000000;width: 73%;">{{item.text}}
					</view>
					<radio-group name="openWay" style="margin-left: 20upx;" @tap='selectWay(item)'>
						<label class="tui-radio">
							<radio color="#FE6D70" :checked="openWay === item.id ? true : false"
								style="transform:scale(0.8)" />
						</label>
					</radio-group>
				</view>
			</view>
			<view class="btn" @click="pay(1)">{{$t('purse.cz')}}</view>

			<view class="margin-top-xs text-sm">
				<radio-group name="openWay" @tap.stop='bindchecked()'>
					<label class="tui-radio">
						<radio color="#FE6D70" :checked="checked" style="transform:scale(0.6)" />
					</label>
				</radio-group>
				{{$t('purse.czxy')}}<text style="color:#FE6D70 ;"
					@click.stop="goNav('/my/setting/userCZxieyi')">《{{$t('set.yhczxy')}}》</text>{{$t('index.ji')}}<text
					style="color:#FE6D70 ;" @click.stop="goNav('/my/setting/qsnCZxieyi')">《{{$t('set.qsnxy')}}》</text>
			</view>

		</view>

	</view>
</template>

<script>
	import configdata from '@/common/config.js';
	export default {
		data() {
			return {
				bgColor: 'rgba(0,0,0,0)',
				bgColors: '#ffffff',
				fixeds: false,


				money: 0,

				Profit: 0,
				openLists: [],
				openWay: 1,

				placeholder: '',
				payClassifyId: '',
				price:'',
				tabIndex: 0,

				total: 0,
				payPrice: '',
				checked: false,
				value: '',
				wallet: [],

				moneytotal: ''
			}
		},
		onLoad(option) {
			uni.setNavigationBarTitle({
				title: this.$t('purse.top-up')
			})


			let ttPaySel = this.$queue.getData('ttPaySel')
			let ttSripe = this.$queue.getData('ttSripe')
			let openLists = {}

			if (ttPaySel != '否') {
				openLists = {
					image: '/static/pay/pay.png',
					text: this.$t('pay.gjzp'),
					id: 1
				}
				this.openLists.push(openLists)
				this.openWay = 1
			}
			if (ttSripe != '否') {
				openLists = {
					image: '/static/pay/sct.png',
					text: this.$t('pay.str'),
					id: 2
				}
				this.openLists.push(openLists)
				this.openWay = 3
			}
			openLists = {
				image: '../static/yue.png',
				text: this.$t('pay.sypay'), //收益支付
				id: 3
			}
			this.openLists.push(openLists)



		},
		onShow() {

			this.getMoneyjinbu() //获取金币余额
			this.getMoney() //获取余额

			this.geiPrice()

		},
		methods: {
			// 获取充值分类  价格
			geiPrice() {
				this.$Request.get("/app/coin/query").then(res => {
					if (res.code == 0) {
						uni.hideLoading();
						this.wallet = res.data
						this.payClassifyId = res.data[0].id
						this.price =  res.data[0].price
					}
				});
			},
			change(e) {
				console.log(e)
				if (e) {
					this.tabIndex = -1
					this.payClassifyId = ''
					this.price = ''
				} else {
					this.tabIndex = 0
					this.payClassifyId = this.wallet[0].id
					this.price = this.wallet[0].price
					
				}
			},
			bindchecked() {
				this.checked = !this.checked
			},

			goNav(url) {
				uni.navigateTo({
					url
				})
			},
			Tabactive(index, ite) {
				this.tabIndex = index
				this.payClassifyId = ite.id
				this.price = ite.price
				this.value = ''

			},
			// 我的余额
			getMoney() {
				this.$Request.get("/app/userMoney/selectMyMoney").then(res => {
					if (res.code == 0 && res.data) {
						this.moneytotal = res.data.money
					}
				});

			},
			// 我的金币余额
			getMoneyjinbu() {
				this.$Request.get("/app/coin/userBlanace").then(res => {
					if (res.code == 0 && res.data) {
						this.money = res.data.coinBalance
					}
				});
			},
			selectWay: function(item) {
				this.openWay = item.id;
			},
			pay(e) {
				if (!this.checked) {
					uni.showToast({
						title: this.$t('purse.ydxy'), //'请阅读并同意协议',
						icon: 'none'
					})
					return
				}

				if (e == 2) {
					if (parseInt(this.payPrice) < 100) {
						uni.showToast({
							title: this.$t('purse.plazs'), //'请输入大于等于100的整数',
							icon: 'none'
						})
						return
					}
					if (!/^\d+$/.test(this.payPrice)) {
						uni.showToast({
							icon: 'none',
							title: this.$t('purse.plaqss'), //'请输入正确金额,不能包含中文,英文,特殊字符和小数'
						});
						return;
					}

				}

				if (this.openWay == 1) {
					let that = this
					let payWay = ''
					// #ifdef H5
					payWay = 1
					// #endif
					// #ifdef APP
					payWay = 2
					// #endif
					let data = {
						money:that.price?that.price:that.value,
						payType:1,//1金币充值 2支付金币 3购买vip
						params:{
							coinId: that.payClassifyId,
							payWay:payWay,
							redirectUrl:'/my/wallet/chongzhi'
						}
						// rechargeId
						// indentId
						// payWay
						// payType
						// params
					}
					that.$Request.postJson('/app/paypal/pay',data).then(
						red => {
							uni.hideLoading();
							if (red.code == 0) {
								// #ifdef H5
								uni.hideLoading();
								window.location.href = red.msg; //H5端跳转到paypal支付页面
								// #endif
								// #ifdef APP-PLUS
								let clientId = uni.getStorageSync('paypalClientId')
								let orderInfo = {
									"clientId": clientId, //开发者中心clientId
									"orderId": red.msg, //订单id
									"userAction": "continue", //按钮样式 paynow/continue
									"currency": "USD", //币种
									"environment": "sandbox" //运行环境 sandbox(沙盒) / live(线上)
								};
								uni.getProvider({
									service: 'payment',
									success: function(res) {
										uni.requestPayment({
											"provider": "paypal",
											"orderInfo": orderInfo,
											success: function(response) {
												uni.showLoading({
													title: that.$t(
														'index.jiazai'
													)
												})
												that.$Request.getT(
													'/app/payPal/checkPay?payWay=1&token=' +
													red.msg).then(ret => {
													console.log(ret)
													if (ret === 'ok') {
														uni
															.hideLoading();
														that
															.getMyMoney();
													} else {
														uni
															.hideLoading();
														that.$queue
															.showToast(
																that
																.$t(
																	'cz.payerr'
																))
													}
												});
											},
											fail: function(err) {
												console.log('fail:' + JSON
													.stringify(
														err));
												that.$queue.showToast(that.$t(
													'cz.payerr'));
											}
										});
									},
									fail(e) {
										console.log(e)
									}
								});
								// #endif
							}
						});


				} else if (this.openWay == 2) {
					let that = this
					let payWay = ''
					// #ifdef H5
					payWay = 1
					// #endif
					// #ifdef APP
					payWay = 2
					// #endif
					let publishKey = uni.getStorageSync('publishKey');
					let data = {
						money:that.price?that.price:that.value,
						payType:1,//1金币充值 2支付金币 3购买vip
						params:{
							coinId: that.payClassifyId,
							payWay:payWay,
							redirectUrl:'/my/wallet/chongzhi'
						}
					}
					that.$Request.postJson('/app/stripe/pay',data)
					// that.$Request.postT('/app/stripePay/pay?indentId=' + that.order.indentId +
					// 		'&successUrl=my/wallet/chongzhi?indentNumber=' + that.indentNumber +
					// 		'&cancelUrl=my/wallet/chongzhi?indentNumber=' + that.indentNumber +
					// 		'&paymentType=2&stripeType=' + payWay)
					
						.then(
							red => {
								uni.hideLoading();
								if (red.code == 0) {
									// #ifdef H5
									uni.hideLoading();
									window.location.href = red.msg; //H5端跳转到stripe支付页面
									// #endif
									// #ifdef APP-PLUS
									//订单对象
									var orderInfo = {
										"customer": "", //Customer
										"ephemeralKey": "", //临时访问Customer的Key
										"isAllowDelay": true, //是否支持延迟支付  默认false
										"merchantName": "DCloud", //商户名
										"paymentIntent": "" + red.msg, //订单信息
										"publishKey": "" + publishKey, //公钥
										"billingDetails": { //账单信息(可选)
											"name": "",
											"email": "",
											"phone": "",
											"address": {
												"city": "",
												"country": "CN", //国家代码(ISO 3166-1 alpha-2)
												"line1": "",
												"line2": "",
												"postalCode": "",
												"state": ""
											}
										}
									};

									//发起支付
									uni.getProvider({
										service: 'payment',
										success: function(res) {
											uni.requestPayment({
												"provider": "stripe",
												"orderInfo": orderInfo,
												success(res) {
													uni.showLoading({
														title: that.$t(
															'index.jiazai')
													})
													uni.hideLoading();
													that.getMyMoney();
												},
												fail: function(err) {
													console.log('fail:' + JSON
														.stringify(
															err));
													that.$queue.showToast(that.$t(
														'cz.payerr'));
												}
											});
										},
										fail: function(err) {
											console.log('fail:' + JSON.stringify(
												err));
										}
									});
									// #endif

								} else {
									console.log('fail:' + JSON.stringify(red));
									that.$queue.showToast(red.msg)
								}
							});
				} else if (this.openWay == 3) {
					// 余额支付
					if (this.moneytotal < this.price) {
						uni.showToast({
							title: this.$t('purse.yebzs'), //'余额不足，请使用其他支付方式',
							icon: 'none'
						})
						return
					}
					let data = {
						coinId: this.payClassifyId,
						otherCoin: this.value
					}
					this.$Request.postJson('/app/userMoney/buyCoin', data).then(ret => {
						if (ret.code == 0) {
							uni.showToast({
								title: this.$t('purse.payok'), //'支付成功',
								icon: 'none'
							});
							this.value = ''
							this.getMoney() //获取余额
							this.getMoneyjinbu() //获取金币余额
							setTimeout(function() {
								uni.hideLoading();
							}, 1000);
						} else {
							uni.hideLoading()
							uni.showToast({
								title: ret.msg,
								icon: 'none'
							})
						}

					});
				}


			},

		}
	}
</script>

<style lang="less">
	page {
		background: #FFFFFF;
	}

	.bg {
		background: #FFFFFF;
	}

	.active {
		background-color: #FFF2F2 !important;
		border: 1px solid #FE6D70 !important;
	}

	.col2 {
		color: #FFFFFF;
	}

	.zhifuSlect_btn {
		justify-content: center;
		border-radius: 15upx;
		padding: 20upx;
		display: flex;
		background-color: #FFFFFF;
		// width: 320upx;
		align-items: center;
		height: 80upx;
		color: #000000;
		flex: 1;
		margin: 0 15rpx;

		image {
			width: 50upx;
			height: 50upx;
			border-radius: 50upx;
		}
	}

	.title_btn {
		height: 88upx;
		line-height: 88upx;
		background-color: #FFFFFF;
	}

	.btn {
		width: 100%;
		height: 98rpx;
		background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);
		color: #FFFFFF;
		border-radius: 44upx;
		text-align: center;
		line-height: 98rpx;
		margin-top: 90upx;
		font-weight: bold;
		font-size: 28upx;
		border-radius: 50rpx;


	}

	.bgCol2 {
		background: #FE6D70;
		color: #FFFFFF;
	}

	.headbox {
		position: relative;
		background: #FE6D70;

		.headMoney {
			position: absolute;
			bottom: 120rpx;
			left: 40rpx;
			z-index: 999;

			.tit {
				font-family: PingFang SC;
				// font-weight: bold;
				font-size: 30rpx;
				color: #FFFFFF;
			}

			.price {
				font-family: DINPro;
				font-weight: 500;
				font-size: 68rpx;
				color: #FFFFFF;

				image {
					width: 35rpx;
					height: 35rpx;
					margin-left: 10rpx;
				}
			}

			.mmingxi {
				font-family: PingFang SC;
				font-weight: 500;
				font-size: 26rpx;
				color: #FFFFFF;

				image {
					width: 11rpx;
					height: 18rpx;
					margin-left: 10rpx;
				}
			}

		}
	}

	.conten {
		background: #FFFFFF;
		border-radius: 32rpx 32rpx 0 0;
		padding: 30rpx;
		position: relative;
		top: -70rpx;
		left: 0;
		right: 0;
		z-index: 99;

		.title {
			font-family: PingFang SC;
			font-weight: bold;
			font-size: 32rpx;
			color: #333333;
		}

		.iputbox {
			background: #F4F4F4;
			border-radius: 16rpx;
			display: flex;
			align-items: center;
			height: 100rpx;
			padding: 0 30rpx;

			.plassinput {
				font-family: PingFang SC;
				font-weight: 500;
				font-size: 26rpx;
				color: #999999;
			}
		}

	}
</style>