<template>
	<view>
		<!-- <view v-if="loading"></view> -->
		<canvas v-if="!tempFilePath" :canvas-id="CanvasID"
			:style="{ width: canvasW + 'px', height: canvasH + 'px' }"></canvas>
		<image v-else lazy-load :src="tempFilePath" mode="widthFix" class="is-response"
			@longpress="toSave(tempFilePath)"></image>
	</view>
</template>

<script>
	var _this;
	export default {
		name: 'wm-poster',
		props: {
			CanvasID: {
				//CanvasID 等同于 canvas-id
				Type: String,
				default: 'PosterCanvas'
			},
			imgSrc: {
				//展示图
				Type: String,
				default: ''
			},
			QrSrc: {
				//二维码
				Type: String,
				default: ''
			},
			Title: {
				//文本内容
				Type: String,
				default: '面芽搭子'
			},
			TitleColor: {
				//标题颜色
				Type: String,
				default: '#000000'
			},
			TitColor: {
				//标题颜色
				Type: String,
				default: '#a8a8a8'
			},
			LineType: {
				//标题显示行数		（注超出2行显示会导致画布布局絮乱）
				Type: [String, Boolean],
				default: true
			},
			PriceTxt: {
				//价格值
				Type: String,
				default: ''
			},
			PriceColor: {
				//价格颜色
				Type: String,
				default: '#e31d1a'
			},
			OriginalTxt: {
				//原价值
				Type: String,
				default: ''
			},
			OriginalColor: {
				//默认颜色（如原价与扫描二维码颜色）
				Type: String,
				default: '#b8b8b8'
			},
			Width: {
				//画布宽度  (高度根据图片比例计算 单位upx)
				Type: String,
				default: 686
			},
			CanvasBg: {
				//canvas画布背景色
				Type: String,
				default: '#2AAE68'
			},
			Referrer: {
				//推荐人信息
				Type: String,
				default: '省钱兄电竞精选好物'
			},
			ViewDetails: {
				//描述提示文字
				Type: String,
				default: '长按或识别'
			},
			imgTit: {
				// 项目名
				Type: String,
				default: 'https://wap.mianyazuju.com/image/hbtit.png'
			},
			avatar: {
				Type: String,
				default: 'https://wap.mianyazuju.com/logo.png'
			},
			userName: {
				Type: String,
				default: ''
			},
			hdTime: {
				Type: String,
				default: ''
			},
			hdAdd: {
				Type: String,
				default: ''
			},
			hdTimeImg: {
				Type: String,
				default: 'https://wap.mianyazuju.com/image/hbdata.png'
			},
			hdAddImg: {
				Type: String,
				default: 'https://wap.mianyazuju.com/image/hbadd.png'
			},
		},
		data() {
			return {
				loading: false,
				tempFilePath: '',
				canvasW: 0,
				canvasH: 0,
				canvasImgSrc: '',
				ctx: null
			};
		},
		methods: {
			toSave(url) {
				//#ifndef H5
				uni.getImageInfo({
					src: url,
					success: function(image) {
						console.log('图片信息：', JSON.stringify(image));
						uni.saveImageToPhotosAlbum({
							filePath: image.path,
							success: function() {
								console.log('save success');
								uni.showToast({
									title: '海报已保存相册',
									icon: 'success',
									duration: 2000
								});
							}
						});
					}
				});
				//#endif
			},

			async OnCanvas() {
				this.loading = true;
				// this.$queue.showLoading('海报生成中...');
				_this.ctx = uni.createCanvasContext(_this.CanvasID, this);

				const C_W = uni.upx2px(_this.Width), //canvas宽度
					C_P = uni.upx2px(30), //canvas Paddng 间距
					C_Q = uni.upx2px(120), //二维码或太阳码宽高
					C_T = uni.upx2px(30); //标题图距离宽高

				let _strlineW = 0; //文本宽度
				let _imgInfo = await _this.getImageInfo({
					imgSrc: _this.imgSrc
				}); //广告图

				let _imgTit = await _this.getImageInfo({
					imgSrc: _this.imgTit
				}); //标题图



				let _QrCode = await _this.getImageInfo({
					imgSrc: _this.QrSrc
				}); //二维码或太阳码

				let r = [_imgInfo.width, _imgInfo.height];
				let q = [_QrCode.width, _QrCode.height];
				let t = [_imgTit.width, _imgTit.height];

				let imgW = C_W - C_P * 3;

				if (r[0] != imgW) {
					r[1] = Math.floor((imgW / r[0]) * r[1]);
					r[0] = imgW;
				}

				if (q[0] != C_Q) {
					q[1] = Math.floor((C_Q / q[0]) * q[1]);
					q[0] = C_Q;
				}
				let imgT = Math.floor((C_W - 140) / 2);

				_this.canvasW = C_W;
				_this.canvasH = t[1] + r[1] + q[1] + 90;
				_this.ctx.setFillStyle(_this.CanvasBg); //canvas背景颜色
				_this.ctx.fillRect(0, 0, C_W, _this.canvasH); //canvas画布大小
				//标题图片展示
				_this.ctx.drawImage(_imgTit.path, imgT, C_T, 140, 28);


				//商品图片展示
				// _this.ctx.drawImage(_imgInfo.path, C_P, C_P + 38, _this.canvasW - (2 * C_P), _this.canvasH - 170 -
				// 	C_P - 38); // 图片路径，图片X轴位置，图片y轴位置，图片宽度，图片高度

				// 画中间渐变色区域
				// const gradient = _this.ctx.createLinearGradient(0, 0, _this.canvasW - (2 * C_P), 0);
				// gradient.addColorStop(0, '#FFFFFF'); // 起始颜色  
				// gradient.addColorStop(1, '#FFFFFF'); // 结束颜色  
				// // 绘制圆角矩形  
				// _this.ctx.setFillStyle(gradient); // 设置填充样式为渐变  
				// 开始绘制路径  
				const radius = 10;


				//添加图片展示 end
				const whiteHeight = 170; // 底部白色区域的高度
				// _this.ctx.fillStyle = '#fff'; // 设置填充颜色为白色
				// _this.ctx.fillRect(15, _this.canvasH - whiteHeight, _this.canvasW - (2 * C_P), whiteHeight - 20);


				// 画中间渐变色区域
				const gradient = _this.ctx.createLinearGradient(0, 0, _this.canvasW - (2 * C_P), 0);
				gradient.addColorStop(0, '#FFFFFF'); // 起始颜色  
				gradient.addColorStop(1, '#FFFFFF'); // 结束颜色  
				// 绘制圆角矩形  
				_this.ctx.setFillStyle(gradient); // 设置填充样式为渐变  
				// 开始绘制路径  
				_this.ctx.beginPath();
				// 绘制圆角矩形的四个角  
				const x = C_P;
				const y = _this.canvasH - whiteHeight;
				const width = _this.canvasW - (2 * C_P);
				const height = whiteHeight - 20;
				// const radius = 10;
				_this.ctx.moveTo(x + radius, y); // 左上角开始  
				_this.ctx.lineTo(x + width - radius, y); // 上边线到右边  
				_this.ctx.arc(x + width, y, 0, 1.5 * Math.PI, 0, false); // 右上角  
				_this.ctx.lineTo(x + width, y + height - radius); // 右边线到下边  
				_this.ctx.arc(x + width - radius, y + height - radius, radius, 0, 0.5 * Math.PI,
					false); // 右下角  
				_this.ctx.lineTo(x + radius, y + height); // 下边线到左边  
				_this.ctx.arc(x + radius, y + height - radius, radius, 0.5 * Math.PI, Math.PI,
					false); // 左下角  
				_this.ctx.lineTo(x, y + radius); // 左边线到上边  
				_this.ctx.arc(x, y, 0, Math.PI, 1.5 * Math.PI,
					false); // 左上角  
				_this.ctx.closePath(); // 显式闭合路径
				// 填充路径  
				_this.ctx.fill();


				// canvasBox.fillRect(0, height - whiteHeight * pxRatio, width, whiteHeight * pxRatio);


				//设置文本
				_this.ctx.setFontSize(uni.upx2px(32)); //设置标题字体大小
				//#ifdef APP-PLUS
				_this.ctx.setFontSize(uni.upx2px(36)); //设置标题字体大小
				_this.Title = _this.Title.substring(0, 10)
				//#endif
				_this.ctx.setFillStyle(_this.TitleColor); //设置标题文本颜色
				let _strLastIndex = 0; //每次开始截取的字符串的索引
				let _strHeight = r[1] + C_P * 2 + 30; //绘制字体距离canvas顶部的初始高度

				let _num = 1;
				for (let i = 0; i < _this.Title.length; i++) {
					_strlineW += _this.ctx.measureText(_this.Title[i]).width;

					if (_strlineW > r[0] - 20) {
						if (_num == 2 && _this.LineType) {
							//文字换行数量大于二进行省略号处理
							_this.ctx.fillText(_this.Title.substring(_strLastIndex, i - 8) + '...', C_P * 2,
								_strHeight);
							_strlineW = 0;
							_strLastIndex = i;
							_num++;
							break;
						} else {
							_this.ctx.fillText(_this.Title.substring(_strLastIndex, i), C_P * 2, _strHeight);
							_strlineW = 0;
							_strHeight += 20;
							_strLastIndex = i;
							_num++;
						}
					} else if (i == _this.Title.length - 1) {
						_this.ctx.fillText(_this.Title.substring(_strLastIndex, i + 1), C_P * 2, _strHeight);
						_strlineW = 0;
					}
				}
				//设置文本 end
				//设置价格
				_strlineW = C_P;
				_strHeight += uni.upx2px(40);
				if (_num == 1) {
					_strHeight += 20; //单行标题时占位符
				}
				if (_this.PriceTxt != '') {
					//判断是否有销售价格
					_this.ctx.setFillStyle(_this.PriceColor);
					_this.ctx.setFontSize(uni.upx2px(38));
					_this.ctx.fillText('券后价 ￥' + _this.PriceTxt, _strlineW, _strHeight); //商品价格
					_strlineW += _this.ctx.measureText('券后价 ￥' + _this.PriceTxt).width + uni.upx2px(10);
				}
				// #ifdef H5
				if (_this.PriceTxt != '' && _this.OriginalTxt != '') {
					//判断是否有销售价格且原价
					_this.ctx.setFillStyle(_this.OriginalColor);
					_this.ctx.setFontSize(uni.upx2px(24));
					_this.ctx.fillText(_this.OriginalTxt, _strlineW, _strHeight); //商品原价
				}
				// #endif
				_this.ctx.strokeStyle = _this.OriginalColor;
				_this.ctx.moveTo(_strlineW, _strHeight - uni.upx2px(10)); //起点
				_this.ctx.lineTo(_strlineW + _this.ctx.measureText(_this.OriginalTxt).width, _strHeight - uni.upx2px(
					10)); //终点
				_this.ctx.stroke();
				//设置价格 end

				//添加二维码
				_strHeight += uni.upx2px(20);
				let hiights = _this.canvasH - q[0] - uni.upx2px(90)
				// _this.ctx.drawImage(_QrCode.path, r[0] - q[0] + C_P - 15, hiights, q[0], q[1]);
				//添加二维码 end

				//添加推荐人与描述
				// let hiight = _this.canvasH - uni.upx2px(20) - q[1] / 2
				// _this.ctx.setFillStyle(_this.TitleColor);
				// _this.ctx.setFontSize(uni.upx2px(30));
				// _this.ctx.fillText(_this.Referrer, C_P, hiight);
				// _this.ctx.setFillStyle(_this.OriginalColor);
				// _this.ctx.setFontSize(uni.upx2px(24));
				// _this.ctx.fillText(_this.ViewDetails, C_P, hiight + 20);

				//用户头像
				let avaratHeight = _this.canvasH - q[0] - uni.upx2px(95)
				// _this.ctx.drawImage(_this.avatar, C_P * 2, avaratHeight, 20, 20)

				_this.ctx.setFillStyle(_this.TitColor);
				// 活动人昵称
				_this.ctx.setFontSize(uni.upx2px(26));
				_this.ctx.fillText(_this.userName, C_P * 4, avaratHeight + 12);

				let _hdTimeImg = await _this.getImageInfo({
					imgSrc: _this.hdTimeImg
				}); //活动图

				//活动地址
				let _hdAddImg = await _this.getImageInfo({
					imgSrc: _this.hdAddImg
				});

				// 活动时间
				if (_this.hdTime) {
					_this.ctx.setFontSize(uni.upx2px(26));
					_this.ctx.fillText(_this.hdTime, C_P * 4, avaratHeight + 46);
					_this.ctx.drawImage(_hdTimeImg.path, C_P * 2, avaratHeight + 31, 18, 18);
				}
				if (!_this.hdTime) {
					//活动时间
					if (_this.hdAdd) {
						_this.ctx.setFontSize(uni.upx2px(26));
						if (_this.hdAdd.length >= 10) {
							_this.ctx.fillText(_this.hdAdd.substring(0, _this.hdAdd.length - 4) + '...', C_P * 4,
								avaratHeight + 46);
						} else {
							_this.ctx.fillText(_this.hdAdd, C_P * 4, avaratHeight + 46);
						}
						_this.ctx.drawImage(_hdAddImg.path, C_P * 2, avaratHeight + 31, 18, 18);
					}
				} else {
					//活动时间
					if (_this.hdAdd) {
						_this.ctx.setFontSize(uni.upx2px(26));
						if (_this.hdAdd.length >= 10) {
							_this.ctx.fillText(_this.hdAdd.substring(0, _this.hdAdd.length - 4) + '...', C_P * 4,
								avaratHeight + 75);
						} else {
							_this.ctx.fillText(_this.hdAdd, C_P * 4, avaratHeight + 75);
						}
						_this.ctx.drawImage(_hdAddImg.path, C_P * 2, avaratHeight + 60, 18, 18);
					}
				}



				_this.ctx.setFontSize(uni.upx2px(24));
				_this.ctx.fillText(_this.ViewDetails, C_P * 17, avaratHeight + 75);


				_this.ctx.save(); // 保存当前状态，包括裁剪区域
				_this.ctx.beginPath();
				_this.ctx.arc(r[0] - q[0] + C_P + 15, hiights + 30, q[0] / 2, 0, 2 * Math.PI); // 设置圆心、半径和角度范围  
				_this.ctx.clip(); // 裁剪路径

				// 绘制二维码  
				_this.ctx.drawImage(_this.QrSrc, r[0] - q[0] + C_P - 15, hiights, q[0], q[1]);
				_this.ctx.restore(); // 恢复之前保存的状态，包括取消裁剪

				_this.ctx.setFillStyle(gradient);
				_this.ctx.beginPath();
				// 绘制圆角矩形的四个角  
				const xs = C_P;
				const ys = C_P + 38;
				const widths = _this.canvasW - (2 * C_P);
				const heights = _this.canvasH - 170 - C_P - 38;

				_this.ctx.moveTo(xs + radius, ys); // 左上角开始  
				_this.ctx.lineTo(xs + widths - radius, ys); // 上边线到右边  
				_this.ctx.arc(xs + widths-radius, ys+radius, radius, 1.5 * Math.PI, 0, false); // 右上角  

				_this.ctx.lineTo(xs + widths, ys + heights - radius); // 右边线到下边  
				_this.ctx.arc(xs + widths , ys + heights , 0, 0, 0.5 * Math.PI,false); // 右下角  
				_this.ctx.lineTo(xs + radius, ys + heights); // 下边线到左边  
				_this.ctx.arc(xs , ys + heights , 0, 0.5 * Math.PI, Math.PI,false); // 左下角  
				_this.ctx.lineTo(xs, ys + radius); // 左边线到上边  
				_this.ctx.arc(xs + radius, ys + radius, radius, Math.PI, 1.5 * Math.PI,false); // 左上角  

				_this.ctx.closePath(); // 显式闭合路径
				// 填充路径  
				// _this.ctx.fill();
				//裁剪
				_this.ctx.clip();
				//商品图片展示
				_this.ctx.drawImage(_imgInfo.path, C_P, C_P + 38, _this.canvasW - (2 * C_P), _this.canvasH - 170 -
					C_P - 38); // 图片路径，图片X轴位置，图片y轴位置，图片宽度，图片高度
				uni.downloadFile({
					url: _this.avatar,
					success(resAvatar) {
						if (resAvatar.statusCode === 200) {
							console.log(2222222222)
							_this.ctx.save(); // 保存当前状态，包括裁剪区域
							// 绘制一个裁剪为圆形的图片  
							_this.ctx.beginPath();
							_this.ctx.arc(C_P * 2 + 10, avaratHeight + 10, 10, 0, 2 * Math
								.PI); // 设置圆心、半径和角度范围  
							_this.ctx.clip(); // 裁剪路径  
							// 绘制图片  
							_this.ctx.drawImage(resAvatar.tempFilePath, C_P * 2, avaratHeight, 20, 20);
							_this.ctx.restore(); // 恢复之前保存的状态，包括取消裁剪
							// 将内容绘制到 canvas 上
							// ctx.draw(false, () => {
							// 	console.log(res, '生成的海报')
							// 	// canvas画布转成图片并返回图片地址
							// 	uni.canvasToTempFilePath({
							// 		canvasId: 'poster',
							// 		width: 375,
							// 		height: 673,
							// 		success: (res) => {
							// 			console.log(
							// 				"海报制作成功！"
							// 			);
							// 			uni.hideLoading()
							// 			resolve(res
							// 				.tempFilePath);
							// 		},
							// 		fail: (err) => {
							// 			uni.hideLoading();
							// 			reject(err);
							// 		}
							// 	})
							// });
						} else {
							uni.hideLoading();
							uni.showToast({
								title: '海报制作失败，图片下载失败',
								icon: 'none'
							});
						}
					},
					fail(err) {
						uni.hideLoading();
						// reject(err);
					}
				})
				// _this.ctx.setFontSize(uni.upx2px(24));
				// _this.ctx.setFillStyle(_this.TitleColor);
				// _this.ctx.setFontSize(uni.upx2px(30));
				// let hiight =_this.canvasH -uni.upx2px(20)- q[1] / 2 
				// _this.ctx.fillText(_this.Referrer, C_P, hiight);
				// _this.ctx.setFillStyle(_this.OriginalColor);
				// _this.ctx.fillText(_this.ViewDetails, C_P, hiight + 20);
				//添加推荐人与描述 end
				//延迟后渲染至canvas上
				setTimeout(function() {
					_this.ctx.draw(true, ret => {
						_this.getNewImage();
					});
				}, 600);
			},
			drawRoundRectPath(cxt, width, height, radius) {
				cxt.beginPath(0);
				//从右下角顺时针绘制，弧度从0到1/2PI
				cxt.arc(width - radius, height - radius, radius, 0, Math.PI / 2);

				//矩形下边线
				cxt.lineTo(radius, height);

				//左下角圆弧，弧度从1/2PI到PI
				cxt.arc(radius, height - radius, radius, Math.PI / 2, Math.PI);

				//矩形左边线
				cxt.lineTo(0, radius);

				//左上角圆弧，弧度从PI到3/2PI
				cxt.arc(radius, radius, radius, Math.PI, (Math.PI * 3) / 2);

				//上边线
				cxt.lineTo(width - radius, 0);

				//右上角圆弧
				cxt.arc(width - radius, radius, radius, (Math.PI * 3) / 2, Math.PI * 2);

				//右边线
				cxt.lineTo(width, height - radius);
				cxt.closePath();
			},
			async getImageInfo({

				imgSrc
			}) {
				// console.log(imgSrc,'99999999')
				return new Promise((resolve, errs) => {
					uni.getImageInfo({
						src: imgSrc,
						success: function(image) {
							resolve(image);
						},
						fail(err) {
							errs(err, '666666');
							_this.$queue.showToast('海报生成失败');
							uni.hideLoading()
						}
					});
				});
			},
			getNewImage() {
				uni.canvasToTempFilePath({
						canvasId: _this.CanvasID,
						quality: 1,
						complete: res => {
							_this.tempFilePath = res.tempFilePath;
							_this.$emit('success', res);
							_this.loading = false;
							_this.$queue.showToast('长按图片保存海报');
							uni.hideLoading()
						}
					},
					this
				);
			}
		},
		mounted() {
			_this = this;
			this.OnCanvas();
		}
	};
</script>

<style></style>