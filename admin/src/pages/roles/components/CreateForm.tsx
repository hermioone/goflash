import {
  ProFormSelect,
  ProFormText,
  ModalForm,
  ProForm,
  ProFormUploadButton,
} from '@ant-design/pro-components';
import React, { useEffect, useState } from 'react';
import { useIntl } from '@umijs/max';
import { Form } from 'antd';
import { Upload } from 'antd';
import { getCategoryList } from '@/services/api/category';
import { getStoreList } from '@/services/api/store';
import type { RcFile, UploadFile, UploadProps } from 'antd/es/upload/interface';
import { LoadingOutlined, PlusOutlined } from '@ant-design/icons';
import type { UploadChangeParam } from 'antd/es/upload';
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
      title="Create roles"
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
      onFinish={(data: any) => {
        return props.onSubmit({ imageUrl: imageUrl, ...data });
      }}
    >
      <ProForm.Group>
        <ProFormText
          width="md"
          name="name"
          label="roles name"
          tooltip="roles"
          placeholder="roles"
        />
      </ProForm.Group>
      {/* <ProFormUploadButton
        name="file"
        listType="picture-card"
        headers={{
          token: localStorage.getItem('token'),
        }}
      /> */}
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
        <ProFormSelect
          request={async () => [
            {
              value: 'store.manage',
              label: 'store.manage',
            },
            {
              value: 'brand.manage',
              label: 'brand.manage',
            },
            {
              value: 'system-manage',
              label: 'system-manage',
            },
            {
              value: 'deal.manage',
              label: 'deal-manage',
            },
            {
              value: 'order-manage',
              label: 'order-manage',
            },
            {
              value: 'order.owner',
              label: 'order.owner',
            },
            {
              value: 'category.manage',
              label: 'category.manage',
            },
          ]}
          width="md"
          name="permissions"
          label="permissions"
        />
      </ProForm.Group>
    </ModalForm>
  );
};

export default UpdateForm;
