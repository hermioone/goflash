import {
  ProFormSelect,
  ProFormText,
  ModalForm,
  ProForm,
  ProFormTextArea,
  ProFormMoney,
  ProFormUploadButton,
  ProFormDatePicker,
  ProFormSwitch,
} from '@ant-design/pro-components';
import React, { useEffect, useState } from 'react';
import { useIntl } from '@umijs/max';
import { Form } from 'antd';
import { Upload } from 'antd';
import { DatePicker, Space } from 'antd';
import { getCategoryList } from '@/services/api/category';
import { getStoreList } from '@/services/api/store';
import type { RcFile, UploadFile, UploadProps } from 'antd/es/upload/interface';
import { LoadingOutlined, PlusOutlined } from '@ant-design/icons';
import type { UploadChangeParam } from 'antd/es/upload';
import { uploadMedia, getMedia } from '@/services/api/file';
import { getDealDetail } from '@/services/api/deals';
import { getList } from '@/services/api/brand';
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
  onSubmit: (values: any) => Promise<void>;
  updateModalVisible: boolean;
  values: any;
};
interface RecordType {
  key: string;
  title: string;
  description: string;
}

const UpdateForm: React.FC<UpdateFormProps> = (props) => {
  const intl = useIntl();
  const mockData: RecordType[] = Array.from({ length: 20 }).map((_, i) => ({
    key: i.toString(),
    title: `content${i + 1}`,
    description: `description of content${i + 1}`,
  }));
  console.log(props, 'props');
  const { updateModalVisible, children, values, onCancel } = props;
  // console.log(values.imageUrl, 'values');
  const [form] = Form.useForm();
  const [imageUrl, setImageUrl] = useState<string>(values.imageUrl);
  const [description, setDescription] = React.useState('');
  const [keywords, setKeywords] = React.useState([]);
  const childRef = React.useRef();
  const [initValue, setInitValue] = useState<any>(values);
  useEffect(() => {
    if (values?.id) {
      console.log(values, 'deal values');
      getDealDetail(values.id).then((res) => {
        console.log('res', res);
      });
      setLogoId(values.image?.id);
      setImageUrl(`${SITE_URL}/api/medias/images/${values.image?.id}${values.image?.ext}`);
      setDescription(values.description);
      setInitValue({
        ...values,
        title: values.title,
        categories: values.categories.map((item) => {
          return {
            value: item?.id,
            label: item?.name,
            name: item?.name,
            id: item?.id,
          };
        }),
        store: {
          value: values.store?.id,
          label: values.store?.name,
          name: values.store?.name,
          id: values.store?.id,
        },
        brand: {
          value: values.brand?.id,
          label: values.brand?.name,
          name: values.brand?.name,
          id: values.brand?.id,
        },
      });
      // form.setFieldValue(values.category, values.category?.id);

      // setKeywords(values.keywords);

      // setData(values.keywords);
      setTimeout(() => {
        console.log(values, 'setFieldValue');
      }, 1000);
    }
  }, [values]);
  useEffect(() => {
    // useEffect(()=>{
    form.setFieldsValue({ ...initValue });
    // },[editInitValues])
    console.log(initValue, 'initValue');
  }, [initValue]);
  const [logoId, setLogoId] = useState();
  const [loading, setLoading] = useState(false);

  const getBase64 = (img: RcFile, callback: (url: string) => void) => {
    const reader = new FileReader();
    reader.addEventListener('load', () => callback(reader.result as string));
    reader.readAsDataURL(img);
  };
  useEffect(() => {
    setImageUrl(values.imageUrl);
  }, [values.imageUrl]);
  console.log(imageUrl, 'imageUrl');
  // test
  const handleChange: UploadProps['onChange'] = (info: UploadChangeParam<UploadFile>) => {
    console.log(info, 'info');
    if (info.file.status === 'uploading') {
      setLoading(true);
      return;
    }
    // if (info.file.status === 'done') {
    //   // Get this url from response in real world.
    //   setImageUrl(info.file.response.result.url);
    //   getBase64(info.file.originFileObj as RcFile, () => {
    //     setLoading(false);1
    //   });
    // }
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
      title="Edit Deals"
      form={form}
      initialValues={initValue}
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
        console.log(data, 'onFinish data');
        const categories =
          typeof data?.categories[0] === 'object'
            ? data?.categories.map((item) => item.id)
            : data?.categories;
        // @ts-ignore=
        const result = _.omit(data, ['favoriters', 'keywords']);
        return props.onSubmit({
          ...result,
          categories: categories,
          image: logoId,
          brand: data?.brand.id || data?.brand,
          store: data?.store.id || data?.store,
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
      {/* <ProFormUploadButton
        name="file"
        listType="picture-card"
        headers={{
          token: localStorage.getItem('token'),
        }}
      /> */}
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
      <ProForm.Group>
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
      </ProForm.Group>
      {/* <ProForm.Group>
        <div className="flex-column">
          <div>Keywords（please enter to confirm）</div>
          <AntdInputTag value={keywords} ref={childRef} />
        </div>
      </ProForm.Group> */}
      <ProForm.Group title="imageUrl">
        {/* <ProFormText
          width="md"
          name="imageUrl"
          label="Deals name"
          tooltip="Title"
          placeholder="Title"
        /> */}
        <div className="imgUrl">
          <Upload
            name="file"
            listType="picture-card"
            headers={{
              token: localStorage.getItem('token'),
            }}
            className="avatar-uploader"
            showUploadList={false}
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
            customRequest={async ({ file, onSuccess }) => {
              console.log(file, 'file');
              const formData = new FormData();
              formData.append('image', file);
              const { data } = await uploadMedia(formData);
              onSuccess({ id: data.id, ext: data.ext });
              // TODO: 上传文件的代码
            }}
          >
            {imageUrl ? (
              <img
                src={imageUrl}
                className="imageUrl"
                alt="avatar"
                style={{ width: '100%', height: '100%' }}
              />
            ) : (
              uploadButton
            )}
          </Upload>
        </div>
      </ProForm.Group>
      <ProForm.Group>
        <ProFormMoney
          locale="en-US"
          width="md"
          name="oldPrice"
          label="sellPrice"
          placeholder="sellPrice"
        />
        <ProFormMoney
          locale="en-US"
          width="md"
          name="price"
          label="discountPrice"
          placeholder="discountPrice"
        />
      </ProForm.Group>
      {/* <ProForm.Group>
        <ProFormText width="md" name="linkUrl" label="link" placeholder="link" />
      </ProForm.Group> */}
      {/* <ProForm.Group>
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
          width="sm"
          name="categoryId"
          label="category"
        />
      </ProForm.Group> */}
      {/* <ProForm.Group>
        <ProFormSelect
          request={async () => {
            const result = await getStoreList();
            return result.items.map((item) => {
              return {
                value: item.id,
                label: item.name,
              };
            });
          }}
          width="sm"
          name="allianceId"
          label="Store"
        />
      </ProForm.Group> */}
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
          initialValue={values.store.id}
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
          initialValue={values.brand.id}
          width="sm"
          name="brand"
          label="brand"
        />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormText width="md" name="customOrder" label="customOrder" placeholder="sort" />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormText width="md" name="source" label="source" placeholder="source" />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormSwitch
          label="是否展示"
          name="show"
          width="xs"
        />
        {/* <ProFormSelect
          width="xs"
          name="show"
          label="show"
          options={[
            {
              value: 'true',
              label: '展示',
            },
            {
              value: 'false',
              label: '不展示',
            },
          ]}
        /> */}
      </ProForm.Group>
      {/* <ProForm.Group>
        <ProFormText width="md" name="isTop" label="sort" placeholder="sort" />
      </ProForm.Group> */}
      {/* <ProForm.Group>
        <ProFormSelect
          request={async () => [
            {
              value: true,
              label: 'true',
            },
            {
              value: false,
              label: 'false',
            },
          ]}
          width="xs"
          name="isTop"
          label="isTop"
        />
      </ProForm.Group> */}
    </ModalForm>
  );
};

export default UpdateForm;
