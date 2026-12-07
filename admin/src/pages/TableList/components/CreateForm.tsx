import {
  ProFormSelect,
  ProFormText,
  ModalForm,
  ProForm,
  ProFormUploadButton,
  ProFormMoney,
  ProFormTextArea,
  ProFormGroup,
  ProFormDatePicker,
} from '@ant-design/pro-components';
import React, { useEffect, useState } from 'react';
import { Form } from 'antd';
import { Upload } from 'antd';
import { getCategoryList } from '@/services/api/category';
import { getStoreList } from '@/services/api/store';
import { getList } from '@/services/api/brand';
import type { RcFile, UploadFile, UploadProps } from 'antd/es/upload/interface';
import { LoadingOutlined, PlusOutlined } from '@ant-design/icons';
import type { UploadChangeParam } from 'antd/es/upload';
import { uploadMedia, getMedia } from '@/services/api/file';
import { DatePicker, Space } from 'antd';
import type { DatePickerProps, RangePickerProps } from 'antd/es/date-picker';
import ReactQuill from 'react-quill';
import 'react-quill/dist/quill.snow.css';
export type FormValueType = {
  target?: string;
  template?: string;
  type?: string;
  time?: string;
  frequency?: string;
} & Partial<API.RuleListItem>;

export type UpdateFormProps = {
  onCancel: (flag?: boolean, formVals?: FormValueType) => void;
  onSubmit: (values: FormValueType) => Promise<void>;
  updateModalVisible: boolean;
};
interface RecordType {
  key: string;
  title: string;
  description: string;
}

const UpdateForm: React.FC<UpdateFormProps> = (props) => {
  const { RangePicker } = DatePicker;

  const onChange = (
    value: DatePickerProps['value'] | RangePickerProps['value'],
    dateString: [string, string] | string,
  ) => {
    console.log('Selected Time: ', value);
    console.log('Formatted Selected Time: ', dateString);
  };

  const onOk = (value: DatePickerProps['value'] | RangePickerProps['value']) => {
    console.log('onOk: ', value);
  };
  console.log(props, 'props');
  const { updateModalVisible, children, onCancel } = props;
  const [form] = Form.useForm();
  // useEffect(() => {
  //   form.setFieldsValue({
  //     ...values,
  //   });
  // }, [values]);
  const [loading, setLoading] = useState(false);
  const getBase64 = (img: RcFile, callback: (url: string) => void) => {
    const reader = new FileReader();
    reader.addEventListener('load', () => callback(reader.result as string));
    reader.readAsDataURL(img);
  };
  const [imageUrl, setImageUrl] = useState<string>();
  console.log(imageUrl, 'imageUrl');
  const handleChange: UploadProps['onChange'] = (info: UploadChangeParam<UploadFile>) => {
    console.log(info, 'info');
    if (info.file.status === 'uploading') {
      setLoading(true);
      return;
    }
    if (info.file.status === 'done') {
      // Get this url from response in real world.
      setImageUrl(info.file.response.result.url);
      getBase64(info.file.originFileObj as RcFile, () => {
        setLoading(false);
      });
    }
  };
  const [description, setDescription] = React.useState('');
  const childRef = React.useRef();
  const [data, setData] = React.useState([]);
  const [logoId, setLogoId] = useState();
  const uploadButton = (
    <div>
      {loading ? <LoadingOutlined /> : <PlusOutlined />}
      <div style={{ marginTop: 8 }}>Upload</div>
    </div>
  );
  if (!updateModalVisible) {
    return null;
  }

  return (
    <ModalForm
      title="Create Deals"
      form={form}
      open={updateModalVisible}
      autoFocusFirstInput
      trigger={<>{children}</>}
      modalProps={{
        destroyOnClose: true,
        onCancel: () => {
          onCancel();
        },
      }}
      submitTimeout={2000}
      onFinish={(theData: any) => {
        return props.onSubmit({
          // image: imageUrl ? imageUrl : null,
          ...theData,
          keywords: data,
          image: logoId,
          description: description,
        });
      }}
    >
      <ProForm.Group>
        <ProFormText
          width="md"
          name="title"
          label="Deals name"
          tooltip="Title"
          placeholder="Title"
        />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormText width="md" name="link" label="link" tooltip="link" placeholder="link" />
      </ProForm.Group>
      <ProForm.Group>
        {/* <ProFormTextArea
          width="xl"
          name="description"
          label="description"
          tooltip="description"
          placeholder="description"
        /> */}
        <div className="flex-column ReactQuillForm">
          <div>Description</div>
          <ReactQuill
            theme="snow"
            value={description}
            onChange={setDescription}
            className="ReactQuill"
          />
        </div>
      </ProForm.Group>
      {/* <ProForm.Group>
        <div className="flex-column">
          <div>Keywords（please enter to confirm）</div>
          <AntdInputTag value={data} ref={childRef} />
        </div>
      </ProForm.Group> */}
      {/* <ProFormUploadButton
        name="file"
        listType="picture-card"
        headers={{
          token: localStorage.getItem('token'),
        }}
      /> */}
      <ProFormGroup>
        <div className="flex-column">
          <div>ends At</div>
          <Space direction="vertical" size={12}>
            <ProFormDatePicker
              name="endedAt"
              fieldProps={{
                showTime: { format: 'HH:mm' },
                format: 'YYYY-MM-DD HH:mm',
              }}
            />
          </Space>
        </div>
      </ProFormGroup>
      <ProForm.Group title="image">
        {/* <ProFormText
          width="md"
          name="imageUrl"
          label="Deals name"
          tooltip="Title"
          placeholder="Title"
        /> */}
        <Upload
          name="file"
          listType="picture-card"
          headers={{
            token: localStorage.getItem('token'),
          }}
          className="avatar-uploader"
          showUploadList={false}
          customRequest={async ({ file, onSuccess }) => {
            console.log(file, 'file');
            const formData = new FormData();
            formData.append('image', file);
            const { data: MediasData } = await uploadMedia(formData);
            onSuccess({ id: MediasData.id, ext: MediasData.ext });
            // TODO: 上传文件的代码
          }}
          onChange={async (info) => {
            // 设置图片 URL
            console.log(info);
            if (info.file.status === 'done') {
              // 设置图片 URL
              // const res = await getMedia(info.file.response.id, info.file.response.ext)
              // console.log(res, "res")
              setLogoId(info.file.response.id);
              setImageUrl(
                `${SITE_URL}/api/medias/images/` + info.file.response.id + info.file.response.ext,
              );
            }

            // setImageUrl(data);
          }}
        >
          {imageUrl ? <img src={imageUrl} alt="avatar" style={{ width: '100%' }} /> : uploadButton}
        </Upload>
      </ProForm.Group>
      <ProForm.Group>
        <ProFormMoney
          locale="en-US"
          width="md"
          name="oldPrice"
          label="oldPrice"
          placeholder="sellPrice"
        />
        <ProFormMoney
          locale="en-US"
          width="md"
          name="price"
          label="price"
          placeholder="discountPrice"
        />
      </ProForm.Group>
      {/* <ProForm.Group>
        <ProFormText width="md" name="linkUrl" label="link" placeholder="link" />
      </ProForm.Group> */}
      <ProForm.Group>
        <ProFormSelect
          request={async () => {
            const result = await getCategoryList();
            return result.items.map((item) => {
              return {
                value: item.id,
                label: item.name,
              };
            });
          }}
          // initialValue={{
          //   value: values.category.id,
          //   label: values.category.name,
          //   name: values.category.name,
          // }}
          mode="multiple"
          width="sm"
          name="categories"
          label="categories"
        />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormSelect
          request={async () => {
            const result = await getStoreList({
              limit: 10000,
            });
            return result.items.map((item) => {
              return {
                value: item.id,
                label: item.name,
              };
            });
          }}
          showSearch
          width="sm"
          name="store"
          label="Store"
        />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormSelect
          request={async () => {
            const result = await getList({
              limit: 1000,
            });
            return result.items.map((item) => {
              return {
                value: item.id,
                label: item.name,
              };
            });
          }}
          showSearch
          width="sm"
          name="brand"
          label="brand"
        />
      </ProForm.Group>
      {/* <Transfer
        dataSource={mockData}
        titles={['Source', 'Target']}
        targetKeys={targetKeys}
        selectedKeys={selectedKeys}
        onChange={onChange}
        onSelectChange={onSelectChange}
        onScroll={onScroll}
        render={(item) => item.title}
      /> */}
      <ProForm.Group>
        <ProFormText width="md" name="customOrder" label="customOrder" placeholder="sort" />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormSelect
          request={async () => [
            {
              value: 'true',
              label: 'true',
            },
            {
              value: 'false',
              label: 'false',
            },
          ]}
          width="xs"
          name="isTop"
          label="isTop"
        />
      </ProForm.Group>
    </ModalForm>
  );
};

export default UpdateForm;
