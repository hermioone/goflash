import {
  ProFormSelect,
  ProFormText,
  ModalForm,
  ProForm,
  ProFormDateRangePicker,
} from '@ant-design/pro-components';
import React, { useState } from 'react';
import { useIntl } from '@umijs/max';
import { Form, Transfer } from 'antd';
import type { TransferDirection } from 'antd/es/transfer';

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

  const { updateModalVisible, children, onCancel, values } = props;
  const [formData, setFormData] = useState(values);
  React.useEffect(()=>{
    setFormData({})
    setFormData(values)
  },[values])
  console.log(values, 'values',formData,'formData')
  const [form] = Form.useForm<{ name: string; company: string }>();
  if (!updateModalVisible) {
    return null;
  }
  return (
    <ModalForm<{
      name: string;
      company: string;
    }>
      title="Edit Coupon"
      form={form}
      initialValues={formData}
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
      onFinish={props.onSubmit}
    >
      <ProForm.Group>
        <ProFormText width="md" name="value" label="value" tooltip="value" placeholder="value" />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormText width="md" name="register" label="register" tooltip="register" placeholder="register" />
      </ProForm.Group>
      <ProForm.Group>
        <ProFormText
          width="md"
          name="consume"
          label="consume"
          tooltip="consume"
          placeholder="consume"
        />
      </ProForm.Group>
      {/* <ProForm.Group>
        <ProFormSelect
          request={async () => [
            {
              value: 0,
              label: 'close',
            },
            {
              value: 1,
              label: 'open',
            },
          ]}
          width="xs"
          name="status"
          label="status"
        />
      </ProForm.Group> */}
    </ModalForm>
  );
};

export default UpdateForm;
