import { getList, put, add, deleteItem } from '@/services/api/coupon';
import { PlusOutlined } from '@ant-design/icons';
import type { ActionType, ProColumns, ProDescriptionsItemProps } from '@ant-design/pro-components';
import {
  FooterToolbar,
  PageContainer,
  ProDescriptions,
  ProTable,
} from '@ant-design/pro-components';
import { Button, Drawer, Input, message, Popconfirm } from 'antd';
import React, { useRef, useState, useEffect } from 'react';
import { FormattedMessage, useIntl } from '@umijs/max';
import type { FormValueType } from './components/UpdateForm';
import UpdateForm from './components/UpdateForm';
import CreateForm from './components/CreateForm';
import { Card, Col, Row, Statistic } from 'antd';
import { EditOutlined } from '@ant-design/icons';

/**
 * @en-US Add node
 * @zh-CN 添加节点
 * @param fields
 */
const handleAdd = async (fields: API.RuleListItem) => {
  const hide = message.loading('正在添加');
  try {
    const res = await add({ ...fields });
    if (!res.id) {
      hide();
      message.error(res.message);
      return false;
    } else {
      hide();
      message.success('Added successfully');
      return true;
    }
  } catch (error) {
    hide();
    message.error('Adding failed, please try again!');
    return false;
  }
};

/**
 * @en-US Update node
 * @zh-CN 更新节点
 *
 * @param fields
 */
const handleUpdate = async (fields: any) => {
  const hide = message.loading('Configuring');
  try {
    await put({
      name: fields.name,
      logo: fields.logo.id,
      id: fields.id,
    });
    hide();
    message.success('Configuration is successful');
    return true;
  } catch (error) {
    hide();
    message.error('Configuration failed, please try again!');
    return false;
  }
};

/**
 *  Delete node
 * @zh-CN 删除节点
 *
 * @param selectedRows
 */
const handleRemove = async (selectedRows) => {
  const hide = message.loading('deleting brand item');
  if (!selectedRows) return true;
  try {
    await deleteItem({
      items: [...selectedRows.id],
    });
    hide();
    message.success('Deleted successfully and will refresh soon');
    return true;
  } catch (error) {
    hide();
    message.error('Delete failed, please try again');
    return false;
  }
};

const TableList: React.FC = () => {
  /**
   * @en-US Pop-up window of new window
   * @zh-CN 新建窗口的弹窗
   *  */
  const [createModalVisible, handleModalVisible] = useState<boolean>(false);
  /**
   * @en-US The pop-up window of the distribution update window
   * @zh-CN 分布更新窗口的弹窗
   * */
  const [updateModalVisible, handleUpdateModalVisible] = useState<boolean>(false);

  const [showDetail, setShowDetail] = useState<boolean>(false);

  const actionRef = useRef<ActionType>();
  const [currentRow, setCurrentRow] = useState<API.RuleListItem>();
  const [selectedRowsState, setSelectedRows] = useState<API.RuleListItem[]>([]);
  const [counpon, setCounpon] = useState({
    consume: 10,
    register: 15,
    value: 15,
  });
  useEffect(() => {
    getList().then((res) => {
      console.log(res);
      setCounpon(res);
    });
  }, []);
  /**
   * @en-US International configuration
   * @zh-CN 国际化配置
   * */
  const intl = useIntl();

  const renderRemoveUser = (text: string) => (
    <Popconfirm
      onConfirm={() => {
        handleRemove(currentRow);
      }}
      key="popconfirm"
      title={`confirm to${text}?`}
      okText="confirm"
      cancelText="cancel"
    >
      <a>{text}</a>
    </Popconfirm>
  );

  const columns: ProColumns<API.RuleListItem>[] = [
    {
      title: (
        <FormattedMessage
          id="pages.searchTable.updateForm.ruleName.Store name"
          defaultMessage="Store"
        />
      ),
      dataIndex: 'name',
      render: (dom, entity) => {
        return (
          <a
            onClick={() => {
              setCurrentRow(entity);
              setShowDetail(true);
            }}
          >
            {dom}
          </a>
        );
      },
    },
    // {
    //   title: <FormattedMessage id="pages.searchTable.titleStatus" defaultMessage="Status" />,
    //   dataIndex: 'status',
    //   search: false,
    //   hideInForm: true,
    //   valueEnum: {
    //     0: {
    //       text: <FormattedMessage id="pages.searchTable.nameStatus.close" defaultMessage="close" />,
    //       status: 'close',
    //     },
    //     1: {
    //       text: (
    //         <FormattedMessage
    //           id="pages.searchTable.nameStatus.Published"
    //           defaultMessage="Published"
    //         />
    //       ),
    //       status: 'Open',
    //     },
    //   },
    // },
    // {
    //   title: <FormattedMessage id="pages.searchTable.updatedAt" defaultMessage="updatedAt" />,
    //   search: false,
    //   sorter: true,
    //   dataIndex: 'updatedAt',
    //   valueType: 'dateTime',
    //   renderFormItem: (item, { defaultRender, ...rest }, form) => {
    //     const status = form.getFieldValue('status');
    //     if (`${status}` === '0') {
    //       return false;
    //     }
    //     if (`${status}` === '3') {
    //       return (
    //         <Input
    //           {...rest}
    //           placeholder={intl.formatMessage({
    //             id: 'pages.searchTable.exception',
    //             defaultMessage: 'Please enter the reason for the exception!',
    //           })}
    //         />
    //       );
    //     }
    //     return defaultRender(item);
    //   },
    // },
    {
      title: <FormattedMessage id="pages.searchTable.logo" defaultMessage="imageUrl" />,
      dataIndex: 'logo',
      render: (dom: any, entity) => {
        // const res = getImageUrl(dom.id, dom.ext);
        return [
          <div
            onClick={() => {
              console.log(entity);
            }}
          >
            <img
              src={`${SITE_URL}/api/medias/images/${dom.id}${dom.ext}`}
              alt="img"
              style={{ width: 100, height: 100 }}
            />
          </div>,
        ];
      },
      search: false,
    },
    {
      search: false,
      title: <FormattedMessage id="pages.searchTable.titleOption" defaultMessage="Operating" />,
      dataIndex: 'option',
      valueType: 'option',
      render: (_, record) => {
        const node = renderRemoveUser('delete');
        return [
          <a
            key="config"
            onClick={() => {
              handleUpdateModalVisible(true);
              setCurrentRow(record);
            }}
          >
            <FormattedMessage id="pages.searchTable.config" defaultMessage="Configuration" />
          </a>,
          <a
            key="delete"
            onClick={() => {
              setCurrentRow(record);
            }}
          >
            {node}
          </a>,
        ];
      },
    },
  ];

  return (
    <div>
      <PageContainer>
        <Row gutter={16}>
          <Col span={12}>
            <Card>
              <Statistic
                title="consume gift(去购物平台下单消费赠送)"
                value={counpon?.consume}
                precision={2}
                valueStyle={{ color: '#3f8600' }}
                suffix="积分"
              />
            </Card>
          </Col>
          <Col span={12}>
            <Card>
              <Statistic
                title="register gift(注册赠送)"
                value={counpon?.register}
                precision={2}
                valueStyle={{ color: '#3FA3FF' }}
                suffix="积分"
              />
            </Card>
          </Col>
          <Col span={12}>
            <Card>
              <Statistic
                title="value"
                value={counpon?.value}
                precision={2}
                valueStyle={{ color: '#3FA3FF' }}
                suffix="积分"
              />
            </Card>
          </Col>

          <Col span={12}>
            <div
              onClick={() => {
                handleUpdateModalVisible(true);
              }}
            >
              <Card>
                <Statistic
                  title="edit"
                  value={'edit coupon config'}
                  precision={2}
                  prefix={<EditOutlined />}
                  valueStyle={{ color: '#3FA3FF' }}
                  suffix=""
                />
              </Card>
            </div>
          </Col>
        </Row>
        <UpdateForm
          updateModalVisible={updateModalVisible}
          onCancel={() => {
            handleUpdateModalVisible(false);
          }}
          onSubmit={async (value) => {
            const res = await put(value);
            console.log(res);
            if (res) {
              getList().then((res) => {
                console.log(res);
                setCounpon(res);
              });
              handleUpdateModalVisible(false);
            }
          }}
          values={counpon}
        ></UpdateForm>
      </PageContainer>
    </div>
  );
};

export default TableList;
