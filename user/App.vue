<script>
	export default {
		globalData: {
			$t: ''
		},
		onLaunch: function() {
			this.globalData.$t = val => {
				return this.$t(val);
			}
			console.log('App Launch')
			let that = this;
			// #ifdef APP
			uni.setUserCaptureScreen({
				enable: false,
				success: (res) => {
					console.log("setUserCaptureScreen success: " + JSON.stringify(res));
				},
				fail: (res) => {
					console.log("setUserCaptureScreen fail: " + JSON.stringify(res));
				},
				complete: (res) => {
					console.log("setUserCaptureScreen complete: " + JSON.stringify(res));
				}
			});
			// #endif
			// #ifdef APP || H5
			//这个是获取你当前是否有 正在进行中的通话 或者待同意的通话
			if (uni.getStorageSync('isDial') === '') { //判断是否已经跳转通话页面
				uni.setStorageSync('isDial', false)
			}
			setInterval(() => {
				let userId = uni.getStorageSync('userId')
				if (uni.getStorageSync('token')) {
					that.$Request.get('/app/chat/selectUserChatVideo').then(res => {
						if (res.code == 0 && res.data) {
							// console.log('联系人'+res.data.userId,'自己的'+userId+ '数据')
							console.log(res.data.videoStatus, '状态 , 1是发起 2是通话中 3是已取消 4是已拒绝 5是已结束')
							// console.log(res.data.messageType, '5视频通话 6语音通话')
							// videoStatus 状态  1是发起 2是通话中 3是已取消 4是已拒绝 5是已结束  不过他只会返回1和2
							if (res.data.videoStatus) {
								uni.setStorageSync('videoStatus', res.data.videoStatus)
								uni.setStorageSync('messageType', res.data.messageType) //4视频通话 5语音通话
								if (res.data.videoStatus == 1) {
									if (!uni.getStorageSync('isDial')) {
										// #ifdef APP
										uni.setStorageSync('isDial',true) //跳转通话页面  做标识  true 已跳转 false 未跳转
										let ChatPrice = res.data.messageType == 5 ? res.data
											.videoChatPrice : res.data.voiceChatPrice
										uni.navigateTo({
											url: '/package/pages/game/Voice?byUserId=' + res
												.data
												.userId + '&chatContentId=' + res.data
												.chatContentId + '&ChatPrice=' + ChatPrice +
												'&messageType=' + res.data.messageType +
												'&isUser=2' + '&chatConversationId=' + res.data
												.chatConversationId,
											success() {
												console.log('app跳转')
											
											}
										})
										// #endif
										// #ifdef H5
										uni.setStorageSync('isDial',
											true) //跳转通话页面  做标识  true 已跳转 false 未跳转
										uni.navigateTo({
											url: '/package/pages/game/Voice?byUserId=' +
												res.data.userId +
												'&chatContentId=' + res.data.chatContentId +
												'&isRol=2&messageType=' + res.data
												.messageType + '&chatConversationId=' + res
												.data.chatConversationId
										})
										// #endif

									}

								}
							}

						} else {
							uni.setStorageSync('videoStatus', 4)
						}
					})
				}

			}, 5000)

			// #endif
			// #ifdef MP-WEIXIN
			//是否开启小程序自动登录	957
			that.$Request.get('/app/common/type/957').then(rep => {
				if (rep.code == 0 && rep.data) {
					if (rep.data.value == '是') {
						//没有登录的时候开始自动登录
						if (!uni.getStorageSync('token')) {
							uni.login({
								provider: 'weixin',
								success: function(loginRes) {
									console.log(loginRes, 'code')

									let data = {
										code: loginRes.code
									}
									that.$Request.get('/app/Login/wxLogin', data).then(res => {
										if (res.code == 0 && res.data) {
											uni.setStorageSync('openId', res.data.open_id)
											uni.setStorageSync('unionId', res.data.unionId)
											uni.setStorageSync('flag', res.data.flag)
											uni.setStorageSync('sessionkey', res.data
												.session_key)
											console.log(res.data.flag, 'flagflagflag')
											if (Number(res.data.flag) != 1) {
												let invitationCode = '';
												if (uni.getStorageSync('inviterCode')) {
													invitationCode = uni.getStorageSync(
														'inviterCode')
												}

												let sendData = {
													openId: uni.getStorageSync(
														'openId'),
													unionId: uni.getStorageSync(
														'unionId'),
													userName: '游客',
													avatar: '/static/logo.png',
													sex: '', //性别
													inviterCode: invitationCode, //别人登录进来携带你的邀请码
												};
												let postData = {
													openId: sendData
														.openId, //小程序openId
													unionId: sendData
														.unionId, //unionId
													userName: sendData.userName, //微信名称
													avatar: sendData.avatar, //头像
													sex: sendData.sex, //性别
													phone: '',
													inviterCode: sendData.inviterCode,
												};
												that.$Request.postJson(
														'/app/Login/insertWxUser', postData
													)
													.then(ret => {
														uni.hideLoading();
														if (ret.code == 0) {
															uni.setStorageSync('token',
																ret
																.token)
															uni.setStorageSync(
																'userName',
																ret.user.userName)
															uni.setStorageSync(
																'avatar',
																ret.user.avatar)
															uni.setStorageSync('phone',
																ret
																.user.phone)
															uni.setStorageSync(
																'invitationCode',
																ret
																.user
																.invitationCode)
															uni.setStorageSync('sex',
																ret
																.user.sex)
															uni.setStorageSync(
																'userId',
																ret.user.userId)
															uni.setStorageSync(
																'openId',
																ret.user.openId)

														}
													})
											}

										}
									})

								}
							});
						}
					}
				}
			});
			// #endif


			let userId = uni.getStorageSync('userId')
			that.$queue.setData('ISMap', "否")
			// let setin = setInterval(d => { //定时器，定时去调取聊天未读消息
			// 	let token = uni.getStorageSync('token')
			// 	let ISMap = uni.getStorageSync('ISMap')
			// 	if (token) {
			// 		if (ISMap === "否") {
			// 			that.$Request.getMsg('/app/chat/selectChatCount').then(res => {
			// 				if (res.code === 0) {
			// 					let chatCount = Number(res.data.chatCount) //聊天未读
			// 					let talkMessageCount = Number(res.data.talkMessageCount) //动态未读
			// 					let systemMessageCount = Number(res.data.systemMessageCount) //系统未读
			// 					let giftMessageCount = Number(res.data.giftMessageCount) //礼物未读
			// 					let pingMessageCount = Number(res.data.pingMessageCount) //官方公告
			// 					uni.setStorageSync('chatCount', chatCount)
			// 					uni.setStorageSync('talkMessageCount', talkMessageCount)
			// 					uni.setStorageSync('systemMessageCount', systemMessageCount)
			// 					uni.setStorageSync('giftMessageCount', giftMessageCount)
			// 					uni.setStorageSync('pingMessageCount', pingMessageCount)
			// 					let num = chatCount + talkMessageCount + systemMessageCount +
			// 						giftMessageCount + pingMessageCount

			// 					that.$Request.getMsg('/app/chats/userCount?userId=' +
			// 						userId).then(
			// 						res => {
			// 							if (res.status === 0) {
			// 								res.data = res.data ? res.data : 0;
			// 								uni.setStorageSync('adminmessageCount',
			// 									res.data)
			// 								num = parseInt(parseInt(num) +
			// 									parseInt(res.data))
			// 								if (num == 0) {
			// 									uni.removeTabBarBadge({
			// 										index: 3
			// 									})
			// 									return;
			// 								}
			// 								uni.setTabBarBadge({
			// 									index: 3,
			// 									text: num + ""
			// 								})
			// 							}
			// 						});

			// 				}
			// 			});
			// 		}
			// 	} else {
			// 		uni.removeTabBarBadge({
			// 			index: 3
			// 		})
			// 		clearInterval(setin)
			// 	}
			// }, 5000);


			//#ifdef APP-PLUS
			// APP检测更新 具体打包流程可以参考：https://ask.dcloud.net.cn/article/35667
			plus.screen.lockOrientation('portrait-primary'); //竖屏正方向锁定
			//获取是否热更新过
			const updated = uni.getStorageSync('updated'); // 尝试读取storage

			if (updated.completed === true) {
				// 如果上次刚更新过
				// 删除安装包及安装记录
				console.log('安装记录被删除，更新成功');
				uni.removeSavedFile({
					filePath: updated.packgePath,
					success: res => {
						uni.removeStorageSync('updated');
					}
				});
			} else if (updated.completed === false) {
				uni.removeStorageSync('updated');
				plus.runtime.install(updated.packgePath, {
					force: true
				});
				uni.setStorage({
					key: 'updated',
					data: {
						completed: true,
						packgePath: updated.packgePath
					},
					success: res => {
						console.log('成功安装上次的更新，应用需要重启才能继续完成');
					}
				});
				uni.showModal({
					title: '温馨提示',
					content: '应用将重启以完成更新',
					showCancel: false,
					complete(ret) {
						if (ret.confirm) {
							plus.runtime.restart();
						}
					}
				})
			} else {
				//获取当前系统版本信息
				plus.runtime.getProperty(plus.runtime.appid, widgetInfo => {
					//请求后台接口 解析数据 对比版本
					that.$Request.getT('/app/user/selectNewApp').then(res => {
						console.log("/app/user/selectNewApp___:" + JSON.stringify(res));
						res = res.data[0];
						if (res.wgtUrl && widgetInfo.version < res.version) {
							let downloadLink = '';
							let androidLink = res.androidWgtUrl;
							let iosLink = res.iosWgtUrl;
							let ready = false;
							//校验是是不是热更新
							if (res.wgtUrl.match(RegExp(/.wgt/))) {
								// 判断系统类型
								if (plus.os.name.toLowerCase() === 'android') {
									console.log('安卓系统');
									if (androidLink && androidLink !== '#') {
										// 我这里默认#也是没有地址，请根据业务自行修改
										console.log('发现下载地址');
										// 安卓：创建下载任务
										if (androidLink.match(RegExp(/.wgt/))) {
											console.log('确认wgt热更新包');
											downloadLink = androidLink;
											ready = true;
										} else {
											console.log('安卓推荐.wgt强制更新，.apk的强制更新请您自行修改程序');
										}
									} else {
										console.log('下载地址是空的，无法继续');
									}
								} else {
									console.log('苹果系统');
									if (iosLink && iosLink !== '#') {
										// 我这里默认#也是没有地址，请根据业务自行修改
										console.log('发现下载地址');
										// 苹果(A)：进行热更新（如果iosLink是wgt更新包的下载地址）判断文件名中是否含有.wgt
										if (iosLink.match(RegExp(/.wgt/))) {
											console.log('确认wgt热更新包');
											downloadLink = iosLink;
											ready = true;
										} else {
											console.log('苹果只支持.wgt强制更新');
										}
									} else {
										console.log('下载地址是空的，无法继续');
									}
								}
								if (ready) {
									console.log('任务开始');
									let downloadTask = uni.downloadFile({
										url: downloadLink,
										success: res => {
											if (res.statusCode === 200) {
												// 保存下载的安装包
												console.log('保存安装包');
												uni.saveFile({
													tempFilePath: res.tempFilePath,
													success: res => {
														const packgePath = res
															.savedFilePath;
														// 保存更新记录到stroage，下次启动app时安装更新
														uni.setStorage({
															key: 'updated',
															data: {
																completed: false,
																packgePath: packgePath
															},
															success: () => {
																console
																	.log(
																		'成功保存记录'
																	);
															}
														});
														// 任务完成，关闭下载任务
														console.log(
															'任务完成，关闭下载任务，下一次启动应用时将安装更新'
														);
														downloadTask.abort();
														downloadTask = null;
													}
												});
											}
										}
									});
								} else {
									console.log('下载地址未准备，无法开启下载任务');
								}
							} else {
								//不是热更新是在线更新 校验是否强制升级
								if (res.method == 'true') {
									uni.showModal({
										title: '立即更新',
										content: '应用将重启以完成更新',
										showCancel: false,
										complete(ret) {
											if (ret.confirm) {
												that.$queue.showLoading('下载中...');
												if (uni.getSystemInfoSync().platform ==
													'android') {
													uni.downloadFile({
														url: androidLink,
														success: downloadResult => {
															if (downloadResult
																.statusCode ===
																200) {
																plus.runtime
																	.install(
																		downloadResult
																		.tempFilePath, {
																			force: false
																		},
																		d => {
																			console
																				.log(
																					'install success...'
																				);
																			plus.runtime
																				.restart();
																		},
																		e => {
																			console
																				.error(
																					'install fail...'
																				);
																		}
																	);
															}
														}
													});
												}
												if (uni.getSystemInfoSync().platform ==
													'ios') {
													plus.runtime.openURL(iosLink, function(
														res) {});
												}
											}
										}
									})
								} else {
									uni.showModal({
										title: '发现新版本',
										content: res.des,
										confirmText: '立即更新',
										cancelText: '下次更新',
										complete(ret) {
											if (ret.confirm) {
												that.$queue.showLoading('下载中...');
												if (uni.getSystemInfoSync().platform ==
													'android') {
													uni.downloadFile({
														url: androidLink,
														success: downloadResult => {
															if (downloadResult
																.statusCode ===
																200) {
																plus.runtime
																	.install(
																		downloadResult
																		.tempFilePath, {
																			force: false
																		},
																		d => {
																			console
																				.log(
																					'install success...'
																				);
																			plus.runtime
																				.restart();
																		},
																		e => {
																			console
																				.error(
																					'install fail...'
																				);
																		}
																	);
															}
														}
													});
												}
												if (uni.getSystemInfoSync().platform ==
													'ios') {
													plus.runtime.openURL(iosLink, function(
														res) {});
												}
											}
										}
									})
								}
							}
						}
					});
				});
			}

			//#endif

		},
		onExit() {


			if (uni.getStorageSync('token')) {
				this.$Request.postJson('/app/user/updateOnLine', {
					onLine: 2,
				})
				// this.$Request.get("/app/activityApply/selectActivityApplyList", {
				// 	page: 1,
				// 	limit: 10,
				// 	userId: uni.getStorageSync('userId'),
				// 	status: 2
				// }).then(res => {
				// 	if (res.code == 0) {
				// 		if (res.data.list.length != 0) {
				// 			let activityApplyId = res.data.list[0].activityApplyId
				// 			// uni.navigateTo({
				// 			// 	url: '/my/order/gameMap?activityApplyId=' + activityApplyId
				// 			// })

				// 		}
				// 	}

				// });
			}

		},
		onShow: function() {
			// #ifdef H5
			let ua = navigator.userAgent.toLowerCase();
			console.log(ua.indexOf('micromessenger'))
			if (ua.indexOf('micromessenger') !== -1) {
				// 微信内是否允许访问	1052	否
				this.$Request.get('/app/common/type/1052').then(res => {
					if (res.code == 0 && res.data && res.data.value === '否') {
						uni.navigateTo({
							url: '/my/setting/jiaoyou'
						})
					}
				});
			}
			// #endif
			let that = this
			if (uni.getStorageSync('token')) {
				that.$Request.postJson('/app/user/updateOnLine', {
					onLine: 1,
				}).then(red => { //1 在线 2离线
					if (red.code == 0) {}
				});
			}
			//关键词过滤  602
			that.$Request.getT('/app/common/type/602').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('chatSearchKeys', res.data.value)
					}
				}
			});
			//发布次数配置
			that.$Request.getT('/app/common/type/1047').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('sendNum', res.data.value)
					}
				}
			});
			//客服方式 1企业微信 2系统
			that.$Request.getT('/app/common/type/618').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('SelKeFu', res.data.value)
					}
				}
			});
			//客服AppId 617
			that.$Request.getT('/app/common/type/617').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('SelKeFuAppId', res.data.value)
					}
				}
			});
			// // 余额开关
			that.$Request.getT('/app/common/type/311').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						// #ifdef MP-WEIXIN
						that.$queue.setData('yueSelect', res.data.value)
						// #endif
						// #ifndef MP-WEIXIN
						that.$queue.setData('yueSelect', '是')
						// #endif
					}
				}
			});
			//客服链接 616
			that.$Request.getT('/app/common/type/616').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('SelKeFuLink', res.data.value)
					}
				}
			});
			// 拨打音视频铃声	1057
			that.$Request.getT('/app/common/type/1057').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('MusicUrl', res.data.value)
					}
				}
			});

			//小程序是否上线审核
			// that.$Request.getT('/app/common/type/302').then(res => {
			// 	if (res.code == 0) {
			// 		if (res.data && res.data.value) {
			// 			// #ifdef MP-WEIXIN
			// 			that.$queue.setData('XCXIsSelect', res.data.value)
			// 			that.$queue.setData('shangxianSelect', res.data.value)
			// 			// #endif
			// 			// #ifndef MP-WEIXIN
			// 			that.$queue.setData('XCXIsSelect', '是')
			// 			that.$queue.setData('shangxianSelect', '是')
			// 			// #endif
			// 		}
			// 	}
			// });


			// 是否允许用户创建搭子	832
			that.$Request.getT('/app/common/type/832').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('userfb', res.data.value)
					}
				}
			});
			// 1001是否开启发布猫鼠活动
			that.$Request.getT('/app/common/type/1001').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('maoshuhd', res.data.value)
					}
				}
			});

			// 是否开启海报二维码 921
			that.$Request.getT('/app/common/type/921').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('erweima', res.data.value)
						// that.$queue.setData('erweima', '是')
					}
				}
			});


			// 是否开启发布动态	 963
			that.$Request.getT('/app/common/type/963').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('userfbYx', res.data.value)
					}
				}
			});
			// 是否可以设置报名费	838
			that.$Request.getT('/app/common/type/838').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('userBmf', res.data.value)
					}
				}
			});
			// 最低报名费	846
			that.$Request.getT('/app/common/type/846').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('minHdMoney', res.data.value)
					}
				}
			});
			// 发布搭子提示语	847
			that.$Request.getT('/app/common/type/847').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('releaseTips', res.data.value)
					}
				}
			});
			// 发布搭子最大人数	848
			that.$Request.getT('/app/common/type/848').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('releaseMaxNum', res.data.value)
					}
				}
			});
			// 是否上线开关
			that.$Request.getT('/app/common/type/312').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						// #ifdef MP-WEIXIN
						that.$queue.setData('XCXIsSelect', res.data.value)
						that.$queue.setData('shangxianSelect', res.data.value)
						// #endif
						// #ifndef MP-WEIXIN
						that.$queue.setData('XCXIsSelect', '是')
						that.$queue.setData('shangxianSelect', '是')
						// #endif
					}
				}
			});


			//主页顶部图	843
			that.$Request.getT('/app/common/type/843').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('zyTopImage', res.data.value)
					}
				}
			});

			//获取广告id	859
			that.$Request.getT('/app/common/type/859').then(res => {
				if (res.code == 0 && res.data) {
					that.$queue.setData('unitId', res.data.value)
				}
			});
			// 激励广告id	862
			that.$Request.getT('/app/common/type/862').then(res => {
				if (res.code == 0 && res.data) {
					that.$queue.setData('adUnitId', res.data.value)
				}
			});
			// 是否开启看广告	860
			that.$Request.getT('/app/common/type/860').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('isGuanggao', res.data.value)
					}
				}
			});

			// 语音聊天最低收费	1053
			that.$Request.getT('/app/common/type/1053').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('minVoiceChatPrice', res.data.value)
					}
				}
			});
			// 语音聊天最高收费	1054
			that.$Request.getT('/app/common/type/1054').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('maxVoiceChatPrice', res.data.value)
					}
				}
			});
			// 视频聊天最低收费	1055
			that.$Request.getT('/app/common/type/1055').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('minVideoChatPrice', res.data.value)
					}
				}
			});
			// 视频聊天最高收费	1056
			that.$Request.getT('/app/common/type/1056').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('maxVideoChatPrice', res.data.value)
					}
				}
			});

			//最高佣金 41
			// that.$Request.getT('/app/common/type/41').then(res => {
			// 	if (res.status == 0) {
			// 		if (res.data && res.data.value) {
			// 			that.$queue.setData('maxMoney', res.data.value);
			// 		}
			// 	}
			// });

			//最低佣金
			// that.$Request.getT('/app/common/type/40').then(res => {
			// 	if (res.status == 0) {
			// 		if (res.data && res.data.value) {
			// 			that.$queue.setData('minMoney', res.data.value);
			// 		}
			// 	}
			// });

			//轮播图广告开关
			that.$Request.getT('/app/common/type/916').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('showGG', res.data.value);
					}
				}
			});

			// 是否开启充值 922
			that.$Request.getT('/app/common/type/922').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('isChongzhi', res.data.value)
					}
				}
			});
			// 是否开启礼物赠送0否 1是 964
			that.$Request.getT('/app/common/type/964').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('isGift', res.data.value)
						// that.$queue.setData('isGift', '否')
					}
				}
			});
			// 是否开启礼物赠送0否 1是 964
			// that.$Request.getT('/app/common/type/964').then(res => {
			// 	if (res.code == 0) {
			// 		if (res.data && res.data.value) {
			// 			that.$queue.setData('isGift', res.data.value)
			// 			// that.$queue.setData('isGift', '否')
			// 		}
			// 	}
			// });

			// 是否开启礼物赠送0否 1是 964
			that.$Request.getT('/app/common/type/1002').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('isGift', res.data.value)
						// that.$queue.setData('isGift', '否')
					}
				}
			});
			// 苹果上架开关 1003 
			that.$Request.getT('/app/common/type/1003').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						// #ifdef APP
						// that.$queue.setData('iosShangjia', res.data.value)
						// 获取设备信息
						const systemInfo = uni.getSystemInfoSync();
						if (systemInfo.osName != 'android') {
							that.$queue.setData('iosShangjia', res.data.value)
						} else {
							that.$queue.setData('iosShangjia', '是')
						}
						// #endif
						// #ifndef APP
						that.$queue.setData('iosShangjia', '是')
						// #endif

					}
				}
			});
			//全局是否开启群聊 	1006 0:全部可发 1:所有人都不可发 2:setupGroup==0的可以发
			that.$Request.getT('/app/common/type/1006').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						uni.setStorageSync('isSendQr', res.data.value)
					}
				}
			});
			//表情包数量 	702
			that.$Request.getT('/app/common/type/702').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('bqbNumber', res.data.value)
					}
				}
			});

			// 附近好友最小年龄	1038
			that.$Request.getT('/app/common/type/1038').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('minAge', Number(res.data.value))
					}
				}
			});
			// 附近好友最大年龄	1039
			that.$Request.getT('/app/common/type/1039').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('maxAge', Number(res.data.value))
					}
				}
			});
			// 附近好友最小距离km	1040
			that.$Request.getT('/app/common/type/1040').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('minkm', Number(res.data.value))
					}
				}
			});
			// 附近好友最大距离km	1041
			that.$Request.getT('/app/common/type/1041').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('maxkm', Number(res.data.value))
					}
				}
			});
			// trtc房间ID
			that.$Request.getT('/app/common/type/814').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('trtcAppId', Number(res.data.value))
					}
				}
			});
			
			//446  是否开启邮箱登录
			that.$Request.get('/app/common/type/446').then(res => {
				if (res.code == 0 && res.data) {
					uni.setStorageSync('yxLogin', res.data.value)
				}
			});
			
			//是否开启手机号登录  447
			that.$Request.getT('/app/common/type/447').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.$queue.setData('phoneSel', res.data.value)
					}
				}
			});
			
			// 是否开启paypal支付
			this.$Request.getT('/app/common/type/1061').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('ttPaySel', res.data.value)
					}
				}
			});
			
			// 是否开启sripe支付
			this.$Request.getT('/app/common/type/1062').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('ttSripe', res.data.value)
					}
				}
			});
			
			// paypal支付clientId
			this.$Request.getT('/app/common/type/1063').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						uni.setStorageSync('paypalClientId', res.data.value)
					}
				}
			});
			// stripe支付公钥
			this.$Request.getT('/app/common/type/1064').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('publishKey', res.data.value)
					}
				}
			});
			
			
			// #ifdef APP-PLUS
			// let sysPhone = 1;
			// if (plus.os.name.toLowerCase() === 'android') {
			// 	sysPhone = 1;
			// } else {
			// 	sysPhone = 2;
			// }
			// let clientid = plus.push.getClientInfo().clientid;
			// let userId = this.$queue.getData('userId');
			// if (userId) {
			// 	this.$Request.postT('/app/user/updateClientId?clientId=' + clientid + '&userId=' + userId +
			// 		'&sysPhone=' + sysPhone).then(
			// 		res => {
			// 			console.log(clientid, 'clientidclientid')
			// 		});
			// }
			//#endif

			//#ifdef H5
			// let ua = navigator.userAgent.toLowerCase();
			if (ua.indexOf('micromessenger') !== -1) {
				let openid = uni.getStorageSync('openId');
				let userId = uni.getStorageSync('userId');
				let that = this;
				if (!openid) {
					if (window.location.href.indexOf('?code=') !== -1 || window.location.href.indexOf(
							'&code=') !==
						-1) {
						let code;
						if (window.location.href.indexOf('?code=') !== -1) {
							code = window.location.href.split('?code=')[1].split('&')[0];
						} else {
							code = window.location.href.split('&code=')[1].split('&')[0];
						}
						this.$Request.get('/app/Login/getOpenId?code=' + code).then(ret => {
							uni.setStorageSync('openId', ret.data)

							this.$Request.get('/app/Login/openid/login?openId=' + ret.data).then(
								res => {

									this.$queue.setData("userId", res.user.userId);
									this.$queue.setData("token", res.token);
									this.$queue.setData("phone", res.user.phone);
									this.$queue.setData("userName", res.user.userName);
									this.$queue.setData("avatar", res.user.avatar);
									this.$queue.setData("invitationCode", res.user.invitationCode);
									this.$queue.setData("inviterCode", res.user.inviterCode);
								});
						});
					} else {
						this.$Request.get('/app/common/type/108').then(res => {
							if (res.data.value == '是') {
								window.location.href =
									'https://open.weixin.qq.com/connect/oauth2/authorize?appid=' +
									that.$queue.getWxAppid() +
									'&redirect_uri=' +
									window.location.href.split('#')[0] +
									'&response_type=code&scope=snsapi_userinfo#wechat_redirect';
							}
						});
					}
				}
				if (userId && openid) {
					this.$Request.get('/app/Login/bindOpenId?userId=' + userId + '&openId=' + openid).then(
						res => {});
				}
			}



			//#endif
		},
		onHide: function() {
			console.log('App Hide')
		}
	}
</script>

<style lang="scss">
	/* #ifndef APP-NVUE */
	/*每个页面公共css */
	@import "uview-ui/index.scss";
	@import 'components/colorui/main.css';
	@import 'components/colorui/icon.css';
	@import './static/css/simplepro.css';
	/* #endif */

	page {
		// background-color: #FFFFFF;/
		color: #343546;
	}

</style>