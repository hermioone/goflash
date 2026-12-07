import React from 'react'
import { DatePicker, Space } from 'antd';
import { DownloadOutlined } from '@ant-design/icons';
import { Col, Row } from 'antd';
import { Button } from 'antd';
import {exportOrder} from '../services/api/order'
const { RangePicker } = DatePicker;

export default function Export() {
    const [timedate, setDate] = React.useState<any>(null);
    const onChange = (date, dateString) => {
        console.log(date, dateString);
        setDate(date)
      };
    const getExport =  () =>{
        console.log(timedate)
        // if(!timedate[0] || !timedate[1]) return
        exportOrder({
            star:timedate[0].format('YYYY-MM-DD HH:MM:SS'),
            end:timedate[1].format('YYYY-MM-DD HH:MM:SS')
        }).then(res=>{
            // console.log(new Blob(["\ufeff",res],
            console.log(res,"res")
            let url = window.URL.createObjectURL(new Blob([res.data], 
            {type: 'application/vnd.ms-excel;charset=utf-8'}))
            // let fileName = decodeURI(res.headers['content-disposition']);
            // if (fileName) {
            //     fileName = fileName.substring(fileName.indexOf('=') + 1);
            // }
            // res.blob().then(blob => {}
            // 创建A标签
            // res.blob()
            let link = document.createElement('a')
            link.style.display = 'none'
            link.href = url
            const fileName = decodeURI('ORDER.xlsx');
            link.setAttribute('download', fileName)
            document.body.appendChild(link)
            link.click()
        })
    }
  return (

         <Col span={24} className="bg-white">
         {/* @ts-ignore */}
         <RangePicker onChange={onChange} showTime />
         <Button onClick={()=>{
            getExport()}}
          type="primary" className='button' icon={<DownloadOutlined />} size={"middle"}>
               Download
           </Button>
         </Col>
        )
       
}
