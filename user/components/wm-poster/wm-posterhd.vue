<template>
	<view>
		<!-- <view v-if="loading"></view> -->
		<canvas v-if="!tempFilePath" :canvas-id="CanvasID" @ready="inCanvasReady"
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
				default: false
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
			TitsColor: {
				//白色（如二维码）
				Type: String,
				default: '#FFFFFF'
			},
			Width: {
				//画布宽度  (高度根据图片比例计算 单位upx)
				Type: String,
				default: 686
			},
			CanvasBg: {
				//canvas画布背景色
				Type: String,
				default: 'transparent'
			},
			Referrer: {
				//推荐人信息
				Type: String,
				default: '省钱兄电竞精选好物'
			},
			ViewDetails: {
				//描述提示文字
				Type: String,
				default: '扫一扫，立即报名参加活动'
			},
			ViewDetail: {
				//描述提示文字
				Type: String,
				default: '扫一扫，找到你想要的生活'
			},
			imgTit: {
				// 项目名
				Type: String,
				default: 'https://wap.mianyazuju.com/image/hbtit.png'
			},
			avatar: { //用户头像
				Type: String,
				default: 'https://wap.mianyazuju.com/logo.png'
			},
			userName: { //用户名
				Type: String,
				default: ''
			},
			hdTime: { //活动时间
				Type: String,
				default: ''
			},
			hdAdd: { //活动地址
				Type: String,
				default: ''
			},
			hdTimeImg: { //活动时间图标
				Type: String,
				default: 'https://wap.mianyazuju.com/image/hbdata.png'
			},
			hdAddImg: { //活动地址图标
				Type: String,
				default: 'https://wap.mianyazuju.com/image/hbadd.png'
			},
			sharebg: { //海报背景图
				Type: String,
				default: 'https://wap.mianyazuju.com/image/dxbg.png'
			},
			sex: { //用户性别
				Type: String,
				default: ''
			},
			age: { //用户年龄
				Type: String,
				default: ''
			},
			fbTime: { //发布时间
				Type: String,
				default: ''
			},
			womanColor: { //女生性别背景色
				Type: String,
				default: '#F948B9'
			},
			manColor: { //男生性别背景色
				Type: String,
				default: '#2D95F7'
			},
			womanImg: { //女生图标
				Type: String,
				default: 'https://wap.mianyazuju.com/image/womam.png'
			},
			manImg: { //男生图标
				Type: String,
				default: 'https://wap.mianyazuju.com/image/man.png'
			},
			isActivity: { //动态是否带有活动分享或者活动分享
				Type: [String, Boolean],
				default: false
			}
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
			inCanvasReady() {
				const ctx = uni.createCanvasContext(CanvasID, this);
			},
			toSave(url) {
				//#ifndef H5
				uni.getImageInfo({
					src: url,
					success: function(image) {
						console.log('图片信息：', JSON.stringify(image));
						uni.saveImageToPhotosAlbum({
							filePath: image.path,
							success: function() {
								// console.log('save success');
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
					C_P = uni.upx2px(50), //canvas Paddng 间距	
					C_Q = uni.upx2px(100), //二维码或太阳码宽高
					C_T = uni.upx2px(30); //标题图距离宽高

				let _strlineW = 0; //文本宽度
				let _imgInfo = await _this.getImageInfo({
					imgSrc: _this.imgSrc
				}); //广告图

				// let _imgTit = await _this.getImageInfo({
				// 	imgSrc: _this.imgTit
				// }); //标题图
				let _sharebg = await _this.getImageInfo({
					imgSrc: _this.sharebg
				}); //海报底部背景图


				let _QrCode = await _this.getImageInfo({
					imgSrc: _this.QrSrc
				}); //二维码或太阳码
				console.error(_imgInfo, '图片_imgInfo_imgInfo_imgInfo')
				let r = [500, 800];


				// let r = [_imgInfo.width, _imgInfo.width];
				let q = [_QrCode.width, _QrCode.height];
				// let t = [_imgTit.width, _imgTit.height];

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
				_this.canvasH = r[1] + q[1] + 90;
				_this.ctx.setFillStyle(_this.CanvasBg); //canvas背景颜色
				_this.ctx.fillRect(0, 0, C_W, _this.canvasH); //canvas画布大小
				//标题图片展示
				// _this.ctx.drawImage(_imgTit.path, imgT, C_T, 140, 28);

				//海报底部背景图
				_this.ctx.drawImage(_sharebg.path, 0, 0, _this.canvasW, _this.canvasH);


				const whiteHeight = 85; // 底部二维码的高度
				// _this.ctx.fillRect(15, _this.canvasH - whiteHeight, _this.canvasW - (2 * C_P), whiteHeight - 20);

				//   绘制白色内容框 （可以渐变色区域）
				const gradient = _this.ctx.createLinearGradient(0, 0, _this.canvasW - (2 * C_P), 0);
				gradient.addColorStop(0, '#FFFFFF'); // 起始颜色  
				gradient.addColorStop(1, '#FFFFFF'); // 结束颜色  
				// 绘制圆角矩形  
				_this.ctx.setFillStyle(gradient); // 设置填充样式为渐变  
				_this.ctx.beginPath(); // 开始绘制路径  
				const radius = 24; // 绘制圆角矩形的四个角  
				const x = C_P - uni.upx2px(4);
				const y = C_P;
				// console.log(x, '========', _this.canvasH)
				const width = _this.canvasW - (2 * C_P);
				const height = _this.canvasH - (2 * C_P) - whiteHeight;

				_this.ctx.moveTo(x + radius, y); // 左上角开始  
				_this.ctx.lineTo(x + width - radius, y); // 上边线到右边  
				_this.ctx.arc(x + width - radius, y + radius, radius, 1.5 * Math.PI, 0,
					false); // 右上角  
				_this.ctx.lineTo(x + width, y + height - radius); // 右边线到下边  
				_this.ctx.arc(x + width - radius, y + height - radius, radius, 0, 0.5 * Math.PI,
					false); // 右下角  
				_this.ctx.lineTo(x + radius, y + height); // 下边线到左边  
				_this.ctx.arc(x + radius, y + height - radius, radius, 0.5 * Math.PI, Math.PI,
					false); // 左下角  
				_this.ctx.lineTo(x, y + radius); // 左边线到上边  
				_this.ctx.arc(x + radius, y + radius, radius, Math.PI, 1.5 * Math.PI,
					false); // 左上角  

				_this.ctx.closePath(); // 显式闭合路径
				// 填充路径  
				_this.ctx.fill();


				// canvasBox.fillRect(0, height - whiteHeight * pxRatio, width, whiteHeight * pxRatio);


				//设置文本
				_this.ctx.setFontSize(uni.upx2px(24)); //设置标题字体大小
				//#ifdef APP-PLUS
				_this.ctx.setFontSize(uni.upx2px(28)); //设置标题字体大小
				_this.Title = _this.Title.substring(0, 10)
				//#endif
				_this.ctx.setFillStyle(_this.TitleColor); //设置标题文本颜色
				let _strLastIndex = 0; //每次开始截取的字符串的索引
				let _strHeight = r[1] + C_P * 2 + 30; //绘制字体距离canvas顶部的初始高度

				let _num = 1;
				for (let i = 0; i < _this.Title.length; i++) {

					_strlineW += _this.ctx.measureText(_this.Title[i]).width;
					if (_strlineW > r[0] - 20) {
						if (_num == 1) {
							//文字换行数量大于二进行省略号处理
							_this.ctx.fillText(_this.Title.substring(_strLastIndex, i - 1) + '...', C_P + 10, r[1] +
								10);
							_strlineW = 0;
							_strLastIndex = i;
							_num++;
							break;
						} else {
							_this.ctx.fillText(_this.Title.substring(_strLastIndex, i), C_P + 10, r[1] + 10);
							_strlineW = 0;
							_strHeight += 20;
							_strLastIndex = i;
							_num++;
						}
					} else if (i == _this.Title.length - 1) {
						if (_this.Title.length > 20) {
							_this.ctx.fillText(_this.Title.substring(_strLastIndex, i - 4) + '...', C_P + 10, r[1] +
								10);
						} else {
							_this.ctx.fillText(_this.Title.substring(_strLastIndex, i + 1), C_P + 10, r[1] + 10);
						}

						_strlineW = 0;
					}
				}

				// //设置文本 end
				// //设置价格
				// _strlineW = C_P;
				// _strHeight += uni.upx2px(40);
				// if (_num == 1) {
				// 	_strHeight += 20; //单行标题时占位符
				// }
				// if (_this.PriceTxt != '') {
				// 	//判断是否有销售价格
				// 	_this.ctx.setFillStyle(_this.PriceColor);
				// 	_this.ctx.setFontSize(uni.upx2px(38));
				// 	_this.ctx.fillText('券后价 ￥' + _this.PriceTxt, _strlineW, _strHeight); //商品价格
				// 	_strlineW += _this.ctx.measureText('券后价 ￥' + _this.PriceTxt).width + uni.upx2px(10);
				// }
				// // #ifdef H5
				// if (_this.PriceTxt != '' && _this.OriginalTxt != '') {
				// 	//判断是否有销售价格且原价
				// 	_this.ctx.setFillStyle(_this.OriginalColor);
				// 	_this.ctx.setFontSize(uni.upx2px(24));
				// 	_this.ctx.fillText(_this.OriginalTxt, _strlineW, _strHeight); //商品原价
				// }
				// // #endif
				// _this.ctx.strokeStyle = _this.OriginalColor;
				// _this.ctx.moveTo(_strlineW, _strHeight - uni
				// 	.upx2px(10)); //起点
				// _this.ctx.lineTo(_strlineW + _this.ctx.measureText(_this.OriginalTxt).width, _strHeight - uni
				// 	.upx2px(
				// 		10)); //终点
				// _this.ctx.stroke();
				// //设置价格 end

				//添加二维码
				_strHeight += uni.upx2px(20);
				let hiights = _this.canvasH - q[0] - uni.upx2px(90)
				// _this.canvasW, _this.canvasH
				_this.ctx.drawImage(_QrCode.path, (_this.canvasW / 2) - q[0] / 2, hiights, q[0], q[1]);
				// 添加二维码下的文字
				_this.ctx.setFillStyle(_this.TitsColor);
				_this.ctx.setFontSize(uni.upx2px(24));
				if (_this.isActivity) {
					_this.ctx.fillText(_this.ViewDetails, (_this.canvasW / 2) - q[0] - 20, hiights + q[1] + uni.upx2px(
						40));
				} else {
					_this.ctx.fillText(_this.ViewDetail, (_this.canvasW / 2) - q[0] - 20, hiights + q[1] + uni.upx2px(
						40));
				}




				//添加推荐人与描述
				// let hiight = _this.canvasH - uni.upx2px(20) - q[1] / 2
				// _this.ctx.setFillStyle(_this.TitleColor);
				// _this.ctx.setFontSize(uni.upx2px(30));
				// _this.ctx.fillText(_this.Referrer, C_P, hiight);
				// _this.ctx.setFillStyle(_this.OriginalColor);

				const C_PS = uni.upx2px(20); //canvas Paddng 间距
				//用户头像
				let avaratHeight = _this.canvasH - (whiteHeight + (2 * C_P) + 60)
				// _this.ctx.drawImage(_this.avatar, C_P * 2 , avaratHeight, 30, 30)

				_this.ctx.setFillStyle(_this.TitleColor);
				// 活动人昵称
				_this.ctx.setFontSize(uni.upx2px(26));
				_this.ctx.fillText(_this.userName, C_P * 2 + 30, avaratHeight + 18);

				//发布时间
				if (_this.fbTime) {
					_this.ctx.setFillStyle(_this.TitColor);
					_this.ctx.setFontSize(uni.upx2px(20));
					_this.ctx.fillText(_this.fbTime, C_P * 2 + 80, avaratHeight + 38);
				}
				//用户性别  绘制性别框
				if (_this.sex) { //1 男  2女

					let bgcolor
					if (_this.sex == 2) {
						bgcolor = _this.womanColor
					} else {
						bgcolor = _this.manColor
					}

					const gradient = _this.ctx.createLinearGradient(0, 0, 50, 0);
					gradient.addColorStop(0, bgcolor); // 起始颜色  
					gradient.addColorStop(1, bgcolor); // 结束颜色  
					// 绘制圆角矩形  
					_this.ctx.setFillStyle(gradient); // 设置填充样式为渐变  
					_this.ctx.beginPath(); // 开始绘制路径  
					const radius = 8; // 绘制圆角矩形的四个角  
					const x = C_P * 2 + 30;
					const y = avaratHeight + 24;
					// console.log(x, '========', _this.canvasH)
					const width = 45;
					const height = 15;

					_this.ctx.moveTo(x + radius, y); // 左上角开始  
					_this.ctx.lineTo(x + width - radius, y); // 上边线到右边  
					_this.ctx.arc(x + width - radius, y + radius, radius, 1.5 * Math.PI, 0,
						false); // 右上角  
					_this.ctx.lineTo(x + width, y + height - radius); // 右边线到下边  
					_this.ctx.arc(x + width - radius, y + height - radius, radius, 0, 0.5 * Math.PI,
						false); // 右下角  
					_this.ctx.lineTo(x + radius, y + height); // 下边线到左边  
					_this.ctx.arc(x + radius, y + height - radius, radius, 0.5 * Math.PI, Math.PI,
						false); // 左下角  
					_this.ctx.lineTo(x, y + radius); // 左边线到上边  
					_this.ctx.arc(x + radius, y + radius, radius, Math.PI, 1.5 * Math.PI,
						false); // 左上角  

					_this.ctx.closePath(); // 显式闭合路径
					// 填充路径  
					_this.ctx.fill();

					let _womanImg = await _this.getImageInfo({
						imgSrc: _this.womanImg
					});
					let _manImg = await _this.getImageInfo({
						imgSrc: _this.manImg
					});
					let sexImg
					if (_this.sex == 2) {
						sexImg = _womanImg
					} else {
						sexImg = _manImg
					}
					// C_P * 2 + 20
					// avaratHeight + 24
					_this.ctx.setFontSize(uni.upx2px(22));
					_this.ctx.setFillStyle(_this.TitsColor);
					_this.ctx.fillText(_this.age + '岁', C_P * 2 +46, avaratHeight + 35);
					_this.ctx.drawImage(sexImg.path, C_P * 2 + 35, avaratHeight + 27, 8, 8);
				}

				let _hdTimeImg = await _this.getImageInfo({
					imgSrc: _this.hdTimeImg
				}); //活动图
				_this.ctx.setFillStyle(_this.TitColor);
				//活动地址
				let _hdAddImg = await _this.getImageInfo({
					imgSrc: _this.hdAddImg
				});

				// 活动时间
				if (_this.hdTime && _this.isActivity) {
					console.log('777777')
					_this.ctx.setFontSize(uni.upx2px(20));
					// _this.ctx.fillText(_this.hdTime, C_P * 4, avaratHeight + 46);
					_this.ctx.fillText(_this.hdTime, _this.canvasW / 2 + 62, avaratHeight + 11);
					_this.ctx.drawImage(_hdTimeImg.path, _this.canvasW / 2 + 46, avaratHeight, 14, 14);
				}
				if (!_this.hdTime && _this.isActivity) {
					console.log('888888')
					//活动地址
					if (_this.hdAdd) {
						_this.ctx.setFontSize(uni.upx2px(20));
						if (_this.hdAdd.length >= 10) {
							_this.ctx.fillText(_this.hdAdd.substring(0, _this.hdAdd.length - (_this.hdAdd.length-8)) + '...', _this.canvasW / 2 + 42, avaratHeight + 15);
							_this.ctx.drawImage(_hdAddImg.path, _this.canvasW / 2 + 26, avaratHeight + 4, 14, 14);
						} else {
							_this.ctx.fillText(_this.hdAdd, _this.canvasW / 2 + 62, avaratHeight + 15);
							_this.ctx.drawImage(_hdAddImg.path, _this.canvasW / 2 +44, avaratHeight + 4, 14, 14);
						}
						
					}

				} else {
					console.log('9999999')
					//活动地址
					if (_this.hdAdd && _this.isActivity) {
						_this.ctx.setFontSize(uni.upx2px(20));
						if (_this.hdAdd.length >= 10) {
							_this.ctx.fillText(_this.hdAdd.substring(0, _this.hdAdd.length -  (_this.hdAdd.length-8)) + '...', _this
								.canvasW / 2 + 62, avaratHeight + 30);
						} else {
							_this.ctx.fillText(_this.hdAdd, _this.canvasW / 2 + 62, avaratHeight + 31);
						}
						_this.ctx.drawImage(_hdAddImg.path, _this.canvasW / 2 + 46, avaratHeight + 20, 14, 14);
					}
				}


				// // 画底部二维码
				// const whiteHeight = 120; // 底部白色区域的高度
				// // _this.ctx.fillStyle = '#fff'; // 设置填充颜色为白色


				// // const gradient = _this.ctx.createLinearGradient(0, 0, _this.canvasW - (2 * C_P), 0);
				// // gradient.addColorStop(0, '#FFFFFF'); // 起始颜色  
				// // gradient.addColorStop(1, '#FFFFFF'); // 结束颜色  
				// // // 绘制圆角矩形  
				// // _this.ctx.setFillStyle(gradient); // 设置填充样式为渐变  
				// // 开始绘制路径 



				_this.ctx.save(); // 保存当前状态，包括裁剪区域
				_this.ctx.beginPath();
				// 绘制圆形二维码  
				// _this.ctx.arc(r[0] - q[0] + C_P + 15, hiights + 30, q[0] / 2, 0, 2 *
				// 	Math.PI); // 设置圆心、半径和角度范围  
				// _this.ctx.clip(); // 裁剪路径
				// _this.ctx.drawImage(_this.QrSrc, r[0] - q[0] + C_P - 15, hiights, q[0], q[1]);
				// _this.ctx.restore(); // 恢复之前保存的状态，包括取消裁剪




				//绘制海报图  绘制圆角矩形的四个角  位置
				const radiusimg = 15;
				const xs = C_P + C_PS - uni.upx2px(4);
				const ys = C_P + C_PS;
				const widths = _this.canvasW - (2 * C_P) - (2 * C_PS);
				const heights = _this.canvasH - 170 - C_P - 38 - C_PS;

				_this.ctx.moveTo(xs + radiusimg, ys); // 左上角开始  
				_this.ctx.lineTo(xs + widths - radiusimg, ys); // 上边线到右边  
				_this.ctx.arc(xs + widths - radiusimg, ys + radiusimg, radiusimg, 1.5 * Math.PI, 0,
					false); // 右上角  
				_this.ctx.lineTo(xs + widths, ys + heights - radiusimg); // 右边线到下边  
				_this.ctx.arc(xs + widths - radiusimg, ys + heights - radiusimg, radiusimg, 0, 0.5 * Math.PI,
					false); // 右下角  
				_this.ctx.lineTo(xs + radiusimg, ys + heights); // 下边线到左边  
				_this.ctx.arc(xs + radiusimg, ys + heights - radiusimg, radiusimg, 0.5 * Math.PI, Math.PI,
					false); // 左下角  
				_this.ctx.lineTo(xs, ys + radiusimg); // 左边线到上边  
				_this.ctx.arc(xs + radiusimg, ys + radiusimg, radiusimg, Math.PI, 1.5 * Math.PI, false); // 左上角  

				_this.ctx.closePath(); // 显式闭合路径
				_this.ctx.clip(); //裁剪


				// const canvasWidth = _this.canvasW - (2 * C_P) - (2 * C_PS);
				// const canvasHeight = _this.canvasH - 170 - C_P - 38 - C_PS;
				// var scale = Math.min(canvasWidth / r[0],canvasHeight / r[1]);
				// // var displayWidth = r[0] * scale;
				// var displayHeight = r[0]* scale;
				// // var ctxs = canvas.getContext('2d');
				// _this.ctx.getContext('2d');
				//商品图片展示
				// _this.ctx.drawImage(_imgInfo.path, C_P + C_PS - uni.upx2px(4), C_P + C_PS, canvasWidth, displayHeight); // 图片路径，图片X轴位置，图片y轴位置，图片宽度，图片高度
				// //商品图片展示
				_this.ctx.drawImage(_imgInfo.path, C_P + C_PS - uni.upx2px(4), C_P + C_PS, _this.canvasW - (2 *
					C_P) - (2 * C_PS), _this.canvasH - 170 - C_P - 38 - C_PS); // 图片路径，图片X轴位置，图片y轴位置，图片宽度，图片高度

				_this.ctx.restore(); // 恢复之前保存的状态，包括取消裁剪

				uni.downloadFile({
					url: _this.avatar,
					success(resAvatar) {
						if (resAvatar.statusCode === 200) {
							console.log(2222222222)
							// _this.ctx.save(); // 保存当前状态，包括裁剪区域
							// 绘制一个裁剪为圆形的图片  
							// _this.ctx.beginPath();
							_this.ctx.arc(C_P * 2 + 20 - (2 * C_PS), avaratHeight + 20, 20, 0, 2 * Math
								.PI); // 设置圆心、半径和角度范围  
							_this.ctx.clip(); // 裁剪路径  
							// 绘制图片  
							_this.ctx.drawImage(resAvatar.tempFilePath, C_P * 2 - (2 * C_PS), avaratHeight,
								45,
								45);
							_this.ctx.restore(); // 恢复之前保存的状态，包括取消裁剪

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