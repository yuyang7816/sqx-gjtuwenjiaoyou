<template>
  <div class="nf-form-page" v-loading="dataListLoading">
    <div class="nf-page-hero">
      <a href="#" class="nf-back-link" @click.prevent="prev">
        <icon-svg name="jiantou" class="nf-back-link__icon"></icon-svg>
        返回
      </a>
      <span class="nf-page-hero__badge">团购商户</span>
      <h2 class="nf-page-hero__title">门店修改</h2>
      <p class="nf-page-hero__desc">修改门店基本信息、营业时间与地址坐标，在地图上调整选点后更新绑定用户并保存</p>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-edit-outline"></i>
        <span>基本信息</span>
      </div>
      <el-row :gutter="16" class="nf-form-row">
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">门店名称</span>
            <el-input class="nf-form-input" v-model="storeName" placeholder="请输入门店名称" autosize></el-input>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">负责人</span>
            <el-input class="nf-form-input" v-model="legal" placeholder="负责人" autosize></el-input>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">负责人电话</span>
            <el-input class="nf-form-input" v-model="legalPhone" placeholder="负责人电话" autosize></el-input>
          </div>
        </el-col>
      </el-row>
      <el-row :gutter="16" class="nf-form-row">
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">开始时间</span>
            <el-date-picker class="nf-form-input" v-model="startTime" align="right" type="datetime"
              format="yyyy-MM-dd HH:mm:ss" value-format="yyyy-MM-dd HH:mm:ss" placeholder="选择开始时间">
            </el-date-picker>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">结束时间</span>
            <el-date-picker class="nf-form-input" v-model="endTime" align="right" type="datetime"
              format="yyyy-MM-dd HH:mm:ss" value-format="yyyy-MM-dd HH:mm:ss" placeholder="选择结束时间">
            </el-date-picker>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">选择用户</span>
            <el-input class="nf-form-input" v-model="nickName" placeholder="请选择用户" @focus="userAdd()"></el-input>
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-location-outline"></i>
        <span>地址与坐标</span>
      </div>
      <el-row :gutter="16" class="nf-form-row">
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">详细地址</span>
            <el-input class="nf-form-input" v-model="address" placeholder="请输入详细地址" autosize></el-input>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">门店经度</span>
            <el-input class="nf-form-input" v-model="longitude" autosize readonly></el-input>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">门店维度</span>
            <el-input class="nf-form-input" v-model="latitude" autosize readonly></el-input>
          </div>
        </el-col>
      </el-row>
      <el-row :gutter="16" class="nf-form-row">
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">门店位置</span>
            <el-input class="nf-form-input addressInput" v-model="address"
              placeholder="请输入地址来查找相关位置"></el-input>
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-map-location"></i>
        <span>地图选点</span>
      </div>
      <div id="container1" class="nf-map-container"></div>
    </div>

    <div class="nf-form-actions">
      <el-button size="mini" type="primary" icon="document" @click="prev">返回上一页</el-button>
      <el-button size="mini" type="primary" icon="document" @click="artiReleass">保存</el-button>
    </div>

    <!-- 选择用户-->
    <el-dialog title="选择用户" :visible.sync="dialogFormVisible" center width="80%">
      <div class="nf-dialog-filter">
        <div class="nf-dialog-filter__field">
          <span class="nf-form-field__label">昵称</span>
          <el-input class="nf-form-input nf-form-input--sm" @keydown.enter.native="select1" clearable
            placeholder="请输入昵称" v-model="nickName"></el-input>
        </div>
        <div class="nf-dialog-filter__actions">
          <el-button size="mini" type="primary" icon="document" @click="select1">查询</el-button>
          <el-button size="mini" type="primary" icon="document" @click="cleans">重置</el-button>
        </div>
      </div>
      <el-table v-loading="tableDataLoading" :data="userData.list">
        <el-table-column prop="userId" label="编号">
        </el-table-column>
        <el-table-column prop="nickName" label="微信昵称">
          <template slot-scope="scope">
            <span class="nf-link-brand" style="cursor: pointer;"
              @click="updates(scope.row)">{{scope.row.nickName ? scope.row.nickName : '未绑定'}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="imgUrl" label="图像">
          <template slot-scope="scope">
            <img :src="scope.row.imgUrl" alt="" width="40" height="40">
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地址">
        </el-table-column>
        <el-table-column prop="sex" label="性别">
          <template slot-scope="scope">
            <span v-if="scope.row.sex == 1">男</span>
            <span v-if="scope.row.sex == 2">女</span>
            <span v-if="!scope.row.sex">未知</span>
          </template>
        </el-table-column>
        <el-table-column prop="invitationCode" label="邀请码">
        </el-table-column>
        <el-table-column prop="inviterCode" label="邀请人邀请码" width="120">
        </el-table-column>
        <el-table-column prop="zhifubaoName" label="支付宝名称" width="120">
          <template slot-scope="scope">
            <span>{{scope.row.zhifubaoName ? scope.row.zhifubaoName : '未绑定'}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="zhifubao" label="支付宝账号" width="120">
          <template slot-scope="scope">
            <span>{{scope.row.zhifubao ? scope.row.zhifubao : '未绑定'}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
        </el-table-column>
        <el-table-column prop="state" label="状态">
          <template slot-scope="scope">
            <span v-if="scope.row.state == 1">关注中</span>
            <span v-if="scope.row.state == 2">已取消关注</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="addUser(scope.row)">添加
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-dialog-pagination">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[5, 10, 15, 20]" :page-size="limit" :current-page="page" layout="total,sizes, prev, pager, next"
          :total="userData.totalCount">
        </el-pagination>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import BaiduMap from 'vue-baidu-map/components/map/Map.vue'
  import {
    jsonp
  } from 'vue-jsonp'
  var geocoder, map, markersArray = [];
  export default {
    name: 'Tinymce',
    components: {
      BaiduMap
    },
    data() {
      return {
        page: 1,
        limit: 5,
        boothId: 0,
        inintS: false,
        // 地图相关
        loadingMap: true,
        BMap: '',
        map: '',
        geoc: '',
        keyword: '',
        showMap: false,
        centerAndZoom: '',
        search: '',
        address: '',
        pointLngLat: '',
        center: {
          lng: '',
          lat: ''
        },
        zoom: 13,
        userData: [],
        tableDataLoading: true,
        dialogFormVisible: false,
        uploadVisible: false,
        initLocation: false,
        readonly: true,
        storeName: '',
        legal: '',
        legalPhone: '',
        longitude: '',
        latitude: '',
        startTime: '',
        endTime: '',
        id: '',
        userId: '',
        nickName: '',
        dataListLoading: false,
        dialogVisible: false,
        hasChange: false,
        hasInit: false,
        tinymceId: 'tinymceId',
        height: 235,
        toolbar: [],
        menubar: 'file edit insert view format table',
        languageTypeList: {
          'en': 'en',
          'zh': 'zh_CN'
        },
        // 富文本内容
        content: ''
      }
    },
    watch: {
      content(val) {
        if (!this.hasChange && this.hasInit) {
          this.$nextTick(() => window.tinymce.get(this.tinymceId).setContent(val || ''))
        }
      }
    },
    methods: {
      prev() {
        this.$router.back()
      },
      // 地图初始化
      handler({
        BMap,
        map
      }) {
        this.mapOpen()
        this.BMap = BMap
        this.map = map
        this.loadingMap = true
        var geolocation = new BMap.Geolocation()
        this.geoc = new BMap.Geocoder() // 地址解析对象
        var $this = this
        // 调用百度地图api 中的获取当前位置接口
        geolocation.getCurrentPosition(function(r) {
          let myGeo = new BMap.Geocoder()
          myGeo.getLocation(new BMap.Point(r.point.lng, r.point.lat), function(result) {
            if (result) {
              $this.loadingMap = false
              $this.$set($this, 'pointLngLat', {
                lng: result.point.lng,
                lat: result.point.lat
              })
              map.enableScrollWheelZoom(true) // 开启鼠标滚轮缩放,默认关闭
              $this.addPoint({
                BMap,
                map
              })
            }
          })
        })
      },
      // 添加点位
      addPoint({
        BMap,
        map
      }) {
        map.clearOverlays()
        var point = new BMap.Point(this.pointLngLat.lng, this.pointLngLat.lat)
        let zoom = map.getZoom()
        setTimeout(() => {
          map.centerAndZoom(point, zoom)
        }, 0)
        var marker = new BMap.Marker(point) // 创建标注
        map.addOverlay(marker) // 将标注添加到地图中
      },
      // 点击地图
      getClickInfo(e) {
        this.center = {
          lng: e.point.lng,
          lat: e.point.lat
        }
        this.pointLngLat = {
          lng: e.point.lng,
          lat: e.point.lat
        }
        // 获取点位信息
        let $this = this
        this.geoc.getLocation(e.point, function(rs) {
          var addComp = rs.addressComponents
          $this.pointAddress = addComp.province + addComp.city + addComp.district + addComp.street +
            addComp
            .streetNumber
          $this.address = $this.pointAddress
        })
      },
      // 地图相关
      mapOpen() {
        this.top = this.getScrollTop()
        if (this.top) {
          this.setScrollTop(0)
        }
      },
      // 关闭地图后调用
      mapClose() {
        this.setScrollTop(this.top)
        this.top = 0
        this.showMap = false
      },
      getScrollTop() {
        let scrollTop = 0
        if (document.documentElement && document.documentElement.scrollTop) {
          scrollTop = document.documentElement.scrollTop
        } else if (document.body) {
          scrollTop = document.body.scrollTop
        }
        return scrollTop
      },
      setScrollTop(top) {
        if (!isNaN(top)) {
          if (document.documentElement && document.documentElement.scrollTop !== undefined) {
            document.documentElement.scrollTop = top
          } else if (document.body) {
            document.body.scrollTop = top
          }
        }
      },
      addData() {
        this.dialogFormGps = false
      },
      artiReleass() { //修改门店
        let merchantId = this.$route.query.merchantId
        if (this.storeName == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入门店名称',
            type: 'warning'
          });
          return
        }
        if (this.legal == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入负责人',
            type: 'warning'
          });
          return
        }
        if (this.legalPhone == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入负责人电话',
            type: 'warning'
          });
          return
        }
        if (this.startTime == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请选择营业开启时间',
            type: 'warning'
          });
          return
        }
        if (this.endTime == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请选择营业结束时间',
            type: 'warning'
          });
          return
        }
        if (this.startTime > this.endTime) {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '开始时间不能小于结束时间',
            type: 'warning'
          });
          return
        }
        if (this.address == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入详细地址',
            type: 'warning'
          });
          return
        }
        if (this.userId == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请选择用户',
            type: 'warning'
          });
          return
        }
        this.dataListLoading = true
        this.$http({
          url: this.$http.adornUrl('merchantStore/updateById'),
          method: 'post',
          data: this.$http.adornData({
            'id': this.id,
            'merchantId': merchantId,
            'storeName': this.storeName,
            'legal': this.legal,
            'legalPhone': this.legalPhone,
            'address': this.address,
            'longitude': this.longitude,
            'latitude': this.latitude,
            'startTime': this.startTime,
            'endTime': this.endTime,
            'userId': this.userId
          })
        }).then(({
          data
        }) => {

          if (data && data.code === 0) {
            this.$notify({
              title: '提示',
              duration: 1800,
              message: '修改成功',
              type: 'success',
              onClose: () => {
                this.dataListLoading = false
                this.$router.push({
                  path: '/Storelist',
                  query: {
                    merchantId: merchantId
                  }
                });
              }
            });
          } else {
            this.dataListLoading = false
            this.$notify({
              title: '提示',
              duration: 1800,
              message: data.msg,
              type: 'error'
            });
          }
        })
      },
      // 获取数据列表
      dataSelect() {
        let page = this.page - 1
        let id = this.$route.query.id
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('merchantStore/selectById'),
          method: 'get',
          params: this.$http.adornParams({
            'id': id,
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data
          this.id = returnData.id
          this.storeName = returnData.storeName
          this.legal = returnData.legal
          this.legalPhone = returnData.legalPhone
          this.startTime = returnData.startTime
          this.endTime = returnData.endTime
          this.address = returnData.address
          this.longitude = returnData.longitude
          this.latitude = returnData.latitude
          this.merchantId = returnData.merchantId
          this.userId = returnData.userId
          this.userDateils(this.userId)
          this.getMyLocation();
        })
      },
      handleSizeChange(val) {
        this.limit = val
        this.userSelect()
      },
      handleCurrentChange(val) {
        this.page = val
        this.userSelect()
      },
      // 查询
      select1() {
        this.userSelect()
      },
      // 重置
      cleans() {
        this.nickName = ''
        this.userSelect()
      },
      // 选择用户
      userAdd() {
        this.dialogFormVisible = true
        this.userSelect()
      },
      // 选择用户
      addUser(row) {
        console.log(row)
        this.nickName = row.nickName
        this.userId = row.userId
        this.dialogFormVisible = false
      },
      // 获取数据列表
      userSelect() {
        this.nickName = ''
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('user/selectUserListByNickName'),
          method: 'get',
          params: this.$http.adornParams({
            'page': this.page,
            'limit': this.limit,
            'member': this.member,
            'nickName': this.nickName
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data
          this.userData = returnData
        })
      },
      // 获取用户详情
      userDateils(userId) {
        this.$http({
          url: this.$http.adornUrl('user/selectUserById'),
          method: 'get',
          params: this.$http.adornParams({
            'userId': userId,
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data
          this.nickName = returnData.nickName
        })
      },
      // ···························································
      //定位获得当前位置信息
      getMyLocation() {
        var geolocation = new qq.maps.Geolocation("ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75", "省钱兄圈圈");
        geolocation.getIpLocation(this.showPosition, this.showErr);
        // geolocation.getLocation(this.showPosition, this.showErr);//或者用getLocation精确度比较高
      },
      showPosition(position) {
        console.log(position);
        // this.latitude = position.lat;
        // this.longitude = position.lng;
        // this.city = position.city;
        this.setMap();
      },
      showErr(e) {
        console.log("定位失败", e);
        this.getMyLocation(); //定位失败再请求定位，测试使用
      },
      //位置信息在地图上展示
      setMap() {
        //步骤：定义map变量 调用 qq.maps.Map() 构造函数   获取地图显示容器
        //设置地图中心点
        var myLatlng = new qq.maps.LatLng(this.latitude, this.longitude);
        //定义工厂模式函数
        var myOptions = {
          zoom: 13, //设置地图缩放级别
          center: myLatlng, //设置中心点样式
          mapTypeId: qq.maps.MapTypeId.ROADMAP //设置地图样式详情参见MapType
        }
        // //获取dom元素添加地图信息
        var map = new qq.maps.Map(document.getElementById("container1"), myOptions);
        //给地图添加点击事件

        //给定位的位置添加图片标注
        var marker = new qq.maps.Marker({
          position: myLatlng,
          map: map
        });
        // `````````````
        var that = this;
        if (that.longitude == '') {
          var center = new qq.maps.LatLng(34.34281541842994, 108.93970884382725);
        } else {
          var center = new qq.maps.LatLng(that.latitude, that.longitude);
        }

        var map = new qq.maps.Map(document.getElementById("container1"), {
          center: center,
          zoom: 13
        });
        var marker = new qq.maps.Marker({
          position: center,
          map: map
        });
        var latlngBounds = new qq.maps.LatLngBounds();
        qq.maps.event.addListener(map, "click", function(event) {
          console.log(event, qq.maps);
          that.longitude = event.latLng.getLng(); // 经度
          that.latitude = event.latLng.getLat(); // 纬度
          jsonp('https://apis.map.qq.com/ws/geocoder/v1/?location=' + event.latLng.getLat() + ',' + event
            .latLng
            .getLng() + '&key=ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75&get_poi=1&output=jsonp', {
              myCustomUrlParam: 'veryNice'
            }).then(response => {
            console.log('response', response, response.result.formatted_addresses.recommend)
            that.address = response.result.formatted_addresses.recommend

          }).catch(error => {
            // handle error
          }).then(() => {
            // always executed
          });
          if (markersArray) {
            for (let i in markersArray) {
              markersArray[i].setMap(null);
            }
          }
          var marker = new qq.maps.Marker({
            map: map,
            position: event.latLng
          });
          markersArray.push(marker);

        });
        geocoder = new qq.maps.Geocoder({
          complete: function(result) {
            console.log(result);
            that.longitude = result.detail.location.lng;
            that.latitude = result.detail.location.lat;
            map.setCenter(result.detail.location);
            var marker = new qq.maps.Marker({
              map: map,
              position: result.detail.location
            });
            markersArray.push(marker);
          }
        });
      },
      // 地图定位
      select() {
        console.log(this.detailedAddress)
        // this.address = this.province+ this.city+this.district+this.address
        var addr = this.address
        let that = this
        jsonp('https://apis.map.qq.com/ws/geocoder/v1/?address==' + addr +
          '&key=ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75&get_poi=1&output=jsonp', {
            myCustomUrlParam: 'veryNice'
          }).then(response => {
          // handle success
          console.log('response', response)
          that.longitude = response.result.location.lng; // 经度
          that.latitude = response.result.location.lat; // 纬度
          that.center.lng = response.result.location.lng;
          that.center.lat = response.result.location.lat;

          that.address = response.result.address
          that.setMap()
        }).catch(error => {
          // handle error
        }).then(() => {
          // always executed
        });
      },
    },
    activated() {
      this.dataSelect()
      this.getMyLocation();
    }
  }
</script>

<style scoped="scoped">
  .nf-form-page {
    min-width: 0;
    padding-bottom: 16px;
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

  .nf-form-row + .nf-form-row {
    margin-top: 12px;
  }

  .nf-form-field {
    display: flex;
    flex-direction: column;
    gap: 6px;
    min-width: 0;
  }

  .nf-form-field__label {
    font-size: 13px;
    color: var(--nf-text-regular, #606266);
    line-height: 1.4;
  }

  .nf-form-input {
    width: 100%;
  }

  .nf-form-input--sm {
    width: 200px;
  }

  .nf-map-container {
    width: 100%;
    height: 500px;
    border-radius: 6px;
    overflow: hidden;
    border: 1px solid var(--nf-border, #E8EAED);
  }

  .nf-link-brand {
    color: var(--nf-brand, #ff56b6);
  }

  .nf-form-actions {
    display: flex;
    justify-content: center;
    gap: 16px;
    margin-top: 12px;
    padding: 16px;
    background: var(--nf-card-bg, #fff);
    border: 1px solid var(--nf-border, #E8EAED);
    border-radius: 8px;
    box-shadow: var(--nf-shadow-card, 0 1px 4px rgba(0, 0, 0, .06));
  }

  .nf-form-actions .el-button + .el-button {
    margin-left: 0 !important;
  }

  .nf-dialog-filter {
    display: flex;
    flex-wrap: wrap;
    align-items: flex-end;
    gap: 12px 16px;
    margin-bottom: 12px;
  }

  .nf-dialog-filter__field {
    display: flex;
    flex-direction: column;
    gap: 6px;
  }

  .nf-dialog-filter__actions {
    display: flex;
    gap: 8px;
    padding-bottom: 2px;
  }

  .nf-dialog-pagination {
    text-align: center;
    margin-top: 12px;
  }

  .el-table--enable-row-transition .el-table__body td {
    text-align: center;
  }

  .el-table .cell {
    text-align: center !important;
  }
</style>