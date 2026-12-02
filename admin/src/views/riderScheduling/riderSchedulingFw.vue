<template>
	<div class="nf-list-page nf-map-page">
		<div class="nf-page-hero">
			<a href="#" class="nf-back-link" @click.prevent="prev">
				<icon-svg name="jiantou" class="nf-back-link__icon"></icon-svg>
				返回
			</a>
			<span class="nf-page-hero__badge">电子围栏</span>
			<h2 class="nf-page-hero__title">围栏区域地图</h2>
			<p class="nf-page-hero__desc">在地图上绘制或编辑电子围栏多边形区域，支持绘制、清空与确认保存围栏坐标</p>
		</div>

		<div class="nf-filter-card" v-if="from == 1">
			<div class="nf-filter-card__head">
				<i class="el-icon-edit-outline"></i>
				<span>操作工具</span>
			</div>
			<div class="nf-map-actions">
				<el-button size="mini" type="primary" icon="el-icon-edit" @click="drawing_polygon">绘制地图图形</el-button>
				<el-button size="mini" type="primary" plain icon="el-icon-delete" @click="clear">清空图形</el-button>
				<el-button size="mini" type="warning" icon="el-icon-check" @click="StairNoticeToU">确认修改</el-button>
			</div>
			<p class="nf-map-tip" v-if="textTishi">* {{ textTishi }}</p>
		</div>

		<div class="nf-table-card nf-map-card">
			<div class="nf-table-card__head">
				<i class="el-icon-location-outline"></i>
				<span>地图区域</span>
			</div>
			<div class="nf-map-wrap">
				<div id="container" class="nf-map-container"></div>
			</div>
			<div class="nf-map-guide" v-if="from == 1">
				<p>绘制：鼠标左键点击及移动即可绘制图形</p>
				<p>结束绘制：鼠标左键双击即可结束多边形会自动闭合；单击即可结束</p>
				<p>中断：绘制过程中按下 esc 键可中断该过程</p>
			</div>
		</div>

		<div id="toolControl">
			<div class="toolItem" id="polygon" title="多边形"></div>
		</div>

		<!-- 确认弹框 -->
		<el-dialog title="其他信息" :visible.sync="dialogFormVisibleU" center>
			<div class="nf-dialog-row">
				<span class="nf-dialog-label">是否启用：</span>
				<el-radio-group v-model="isEnable">
					<el-radio :label="0">否</el-radio>
					<el-radio :label="1">是</el-radio>
				</el-radio-group>
			</div>
			<div class="nf-dialog-row">
				<span class="nf-dialog-label">备注：</span>
				<el-input class="nf-dialog-input" v-model="remarks" type="textarea" :rows="2" placeholder="请输入备注"></el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisibleU = false">取 消</el-button>
				<el-button type="primary" @click="StairNoticeToU()">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	var map; // 地图
	var editor; // 编辑器
	var activeType = 'marker'; // 激活的图形编辑类型

	// // 切换激活图层
	// document.getElementById('toolControl').addEventListener('click', (e) => {
	// 	var id = e.target.id;
	// 	if (id !== 'toolControl') {
	// 		document.getElementById(activeType).className = 'toolItem';
	// 		document.getElementById(id).className = 'toolItem active';
	// 		activeType = id;

	// 		editor.setActiveOverlay(id);
	// 	}
	// });


	import {
		jsonp
	} from 'vue-jsonp'
	import {
		provinceAndCityData,
		regionData,
		provinceAndCityDataPlus,
		regionDataPlus,
		CodeToText,
		TextToCode
	} from 'element-china-area-data'
	var geocoder, map, markersArray, infoWindow = [];
	var editor; // 编辑器
	var activeType = 'marker'; // 激活的图形编辑类型
	export default {
		data() {
			return {

				// 地图相关
				longitude: 108.948024, //经度
				latitude: 34.263161, //维度

				options: regionData,
				points: [],
				isEnable: 1,
				remarks: '',
				areaId: '',
				dialogFormVisibleU: false,
				conters: '',
				province: '', //省
				city:'',
				district: '', //区
				from:1,
				textTishi:'',
			}
		},
		methods: {
			// 返回上一级
			prev() {
				this.$router.back()
			},
			drawing_polygon() {
				editor.setActiveOverlay("polygon");
				console.log('-------------------', editor.getSelectedList("polygon"));
				//参数中的"polygon133"即为要进行编辑的MultiPolygon的id（注意方代码有定义）
			},
			//位置信息在地图上展示
			setMap() {
				console.log('地图定位：', this.longitude, this.latitude, )
				var center = new TMap.LatLng(this.latitude, this.longitude);
				if (map) {
					map.destroy();
				}
				map = []
				infoWindow = []
				// 初始化地图
				map = new TMap.Map('container', {
					zoom: 16.5, // 设置地图缩放级别
					pitch: 30,
					center: center, // 设置地图中心点坐标
					// mapStyleId: "style1", //个性化样式
					baseMap: {
						type: 'vector',
						// features: ['base', 'building3d'], // 隐藏矢量文字
					},
				});

				// 初始化几何图形及编辑器
				console.log('new TMap.tools-------------', )
				var polygon = new TMap.MultiPolygon({
					map: map,
				});

				editor = new TMap.tools.GeometryEditor({
					// TMap.tools.GeometryEditor 文档地址：https://lbs.qq.com/webApi/javascriptGL/glDoc/glDocEditor
					map: map, // 编辑器绑定的地图对象
					overlayList: [
						// 可编辑图层 文档地址：https://lbs.qq.com/webApi/javascriptGL/glDoc/glDocEditor#4

						{
							overlay: polygon,
							id: 'polygon',
						},

					],
					actionMode: TMap.tools.constants.EDITOR_ACTION.DRAW, // 编辑器的工作模式
					activeOverlayId: 'marker', // 激活图层
					snappable: true, // 开启吸附
				});

				if (this.points.length > 0) {
					var simplePath = this.points;
					console.log('======', simplePath)
					// 初始化几何图形及编辑器
					editor = new TMap.tools.GeometryEditor({
						map, // 编辑器绑定的地图对象
						overlayList: [ // 可编辑图层
							{
								overlay: new TMap.MultiPolygon({
									map,
									styles: {
										highlight: new TMap.PolygonStyle({
											color: 'rgba(255, 255, 0, 0.6)'
										})
									},
									geometries: [{
										paths: simplePath
									}, ]
								}),
								id: 'polygon',
								selectedStyleId: 'highlight'
							}
						],
						actionMode: TMap.tools.constants.EDITOR_ACTION.INTERACT, // 编辑器的工作模式
						activeOverlayId: 'polygon', // 激活图层
						selectable: true, // 开启点选功能
						snappable: true // 开启吸附
					});
				}


				// 监听绘制结束事件，获取绘制几何图形
				editor.on('draw_complete', (geometry) => {
					console.log('绘制的矩形定位的坐标：', geometry);
					this.points = geometry.paths
					console.log('this.points', this.points)
				});


			},
			// 查询
			phoneSelect() {
				// let searchInput = document.getElementById('searchInput').value; // 获取搜索内容
				// console.log(this.detailadd, this.detailadd.replace(/^\s+|\s+$/gm, ''))
				console.log(this.province + this.city + this.district + this.conters)
				
				if (this.detailadd == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入详细地址',
						type: 'warning'
					});
					return
				} else {
					var add = this.province + this.city + this.district + this.conters
					let that = this
					jsonp('https://apis.map.qq.com/ws/geocoder/v1/?address==' + add +
						'&key=DSQBZ-5MM3P-HEODO-VG6IX-SBRJE-PSBNX&get_poi=1&output=jsonp', {
							myCustomUrlParam: 'veryNice'
						}).then(response => {
						// handle success
						if (response.message == '查询无结果') {
							this.$notify({
								title: '提示',
								duration: 1800,
								message: '详细地址输入有误，请重新输入',
								type: 'warning'
							});
							return
						}
						console.log('response', response)
						that.longitude = response.result.location.lng; // 经度
						that.latitude = response.result.location.lat; // 纬度
						that.city = response.result.address_components.city;
						// that.detailadd = response.result.address_components.street
						// that.detailadd = response.result.address_components.province + response.result
						// 	.address_components.city + response.result.address_components.district + response.result.title
						that.setMap()
					}).catch(error => {
						// handle error
					}).then(() => {
						// always executed
					});
				}
			},
			
				// 清空
				clear() {
						this.points = []
						this.setMap();
					},
					// 确认添加弹框
					queren() {
						// this.isEnable=1
						// this.remarks=''
						this.dialogFormVisibleU = true
					},
					StairNoticeToU() {
						if (this.points.length <=0) {
							this.$notify({
								title: '提示',
								duration: 1800,
								message: '请输入区域定位',
								type: 'warning'
							});
							return
						}
						this.$http({
							url: this.$http.adornUrl('admin/banArea/saveBanArea'),
							method: 'post',
							// params: this.$http.adornParams({
							data: this.$http.adornData({
								'points': this.points,
								// 'isEnable': this.isEnable,
								// 'remarks': this.remarks,
								'areaId': this.areaId,
							})
						}).then(({
							data
						}) => {
							if (data.code == 0) {
								this.$message({
									message: '操作成功',
									type: 'success',
									duration: 1500,
									onClose: () => {
										this.dialogFormVisibleU = false
										this.$router.back()
									}
								})
							} else {
								this.$message({
									message: data.msg,
									type: 'warning',
									duration: 1500,
									onClose: () => {}
								})
							}
						})
					},
					// 系统配置
					xianshi() {
						this.$http({
							url: this.$http.adornUrl('app/common/type/847'),
							method: 'get',
							data: this.$http.adornData({})
						}).then(({
							data
						}) => {
							if (data.code == 0) {
									this.textTishi = data.data.value
									}
						})
						
					},
			},
			mounted() {
				if(this.$route.query.from){
					this.from = this.$route.query.from
				}else{
					this.from = 1
				}
				this.xianshi()
				if (this.$route.query.contexts) {
					var arr = JSON.parse(this.$route.query.contexts).points
					this.isEnable = Number(JSON.parse(this.$route.query.contexts).isEnable)
					this.remarks = JSON.parse(this.$route.query.contexts).remarks
					this.areaId = JSON.parse(this.$route.query.contexts).areaId
					this.longitude = JSON.parse(this.$route.query.contexts).longitude
					this.latitude = JSON.parse(this.$route.query.contexts).latitude
					if (arr.length > 0) {
						var contexts = JSON.parse(this.$route.query.contexts)
						this.points = []
						for (var i in contexts.points) {
							var obj = new TMap.LatLng(contexts.points[i].lat, contexts.points[i].lng)
							this.points.push(obj)
							console.log('`````````', obj, this.isEnable, this.remarks)
						}
					}
				} else {
					let data = {
						key: "ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75", //申请的密钥
						output: "jsonp",
					};
					let url = "https://apis.map.qq.com/ws/location/v1/ip"
					this.$jsonp(url, data).then(res => {
						console.log('获取Ip定位成功----',res.result)
						this.longitude = res.result.location.lng
						this.latitude = res.result.location.lat
						this.province = res.result.ad_info.province
						this.city = res.result.ad_info.city
						this.district = res.result.ad_info.district
					
					}).catch(err => {
						this.$toast('获取Ip定位失败--', err.message)
					})
					
					this.points = []
					this.isEnable = 1
					this.remarks = ''
					this.areaId = ''
				}


				// this.getMyLocation()
				// this.dataSelect()
				this.setMap();
				// this.xianshi()

			}
		}
</script>

<style scoped>
	.nf-map-page {
		overflow-x: hidden;
	}

	.nf-back-link {
		display: inline-flex;
		align-items: center;
		gap: 4px;
		margin-bottom: 12px;
		font-size: 14px;
		color: var(--nf-text-secondary, #909399);
		text-decoration: none;
	}

	.nf-back-link:hover {
		color: var(--nf-brand, #ff56b6);
	}

	.nf-back-link__icon {
		width: 1.2em;
		height: 1.2em;
	}

	.nf-map-actions {
		display: flex;
		flex-wrap: wrap;
		align-items: center;
		gap: 8px;
	}

	.nf-map-tip {
		margin: 12px 0 0;
		font-size: 13px;
		color: #e6a23c;
		line-height: 1.5;
	}

	.nf-table-card__head {
		display: flex;
		align-items: center;
		gap: 8px;
		margin-bottom: 12px;
		font-size: 14px;
		font-weight: 600;
		color: var(--nf-text-primary, #303133);
	}

	.nf-table-card__head i {
		color: var(--nf-brand, #ff56b6);
		font-size: 16px;
	}

	.nf-map-card {
		margin-bottom: 0;
	}

	.nf-map-wrap {
		position: relative;
		border-radius: 6px;
		overflow: hidden;
		border: 1px solid var(--nf-border, #E8EAED);
	}

	.nf-map-container {
		width: 100%;
		height: 70vh;
		min-height: 400px;
	}

	.nf-map-guide {
		margin-top: 12px;
		padding: 12px 16px;
		background: var(--nf-brand-lite, #ffebf6);
		border-radius: 6px;
		border-left: 3px solid var(--nf-brand, #ff56b6);
	}

	.nf-map-guide p {
		margin: 0 0 4px;
		font-size: 13px;
		color: var(--nf-text-regular, #606266);
		line-height: 1.6;
	}

	.nf-map-guide p:last-child {
		margin-bottom: 0;
	}

	.nf-dialog-row {
		margin-bottom: 10px;
	}

	.nf-dialog-label {
		width: 200px;
		display: inline-block;
		text-align: right;
	}

	.nf-dialog-input {
		width: 50%;
	}
</style>

<style>
	#toolControl {
		position: absolute;
		top: 10px;
		left: 0px;
		right: 0px;
		margin: auto;
		width: 252px;
		z-index: 1001;
		display: none;
	}

	.toolItem {
		width: 40px;
		height: 40px;
		float: left;
		margin: 1px;
		padding: 4px;
		border-radius: 3px;
		background-size: 30px 30px;
		background-position: 4px 4px;
		background-repeat: no-repeat;
		box-shadow: 0 1px 2px 0 #e4e7ef;
		background-color: #ffffff;
		border: 1px solid #ffffff;
	}

	.toolItem:hover {
		border-color: #ff56b6;
	}

	.active {
		border-color: #ffd6ec;
		background-color: #ffebf6;
	}

	#marker {
		background: url('https://mapapi.qq.com/web/lbs/javascriptGL/demo/img/marker_editor.png') 100% 100%;
	}

	#polyline {
		background: url('https://mapapi.qq.com/web/lbs/javascriptGL/demo/img/polyline.png') 100% 100%;
	}

	#polygon {
		background: url('https://mapapi.qq.com/web/lbs/javascriptGL/demo/img/polygon.png') 100% 100%;
	}

	#circle {
		background: url('https://mapapi.qq.com/web/lbs/javascriptGL/demo/img/circle.png') 100% 100%;
	}

	#rectangle {
		background: url('https://mapapi.qq.com/web/lbs/javascriptGL/demo/img/rectangle.png') 100% 100%;
	}

	#ellipse {
		background: url('https://mapapi.qq.com/web/lbs/javascriptGL/demo/img/ellipse.png') 100% 100%;
	}
</style>
