import {
  getCategoryList,
  addCategory,
  putCategoryList,
  deleteCategory,
} from '@/services/api/category';
import { PlusOutlined } from '@ant-design/icons';
import type { ActionType, ProColumns, ProDescriptionsItemProps } from '@ant-design/pro-components';
import {
  FooterToolbar,
  ModalForm,
  PageContainer,
  ProDescriptions,
  ProFormText,
  ProFormTextArea,
  ProTable,
} from '@ant-design/pro-components';
import { Button, Drawer, Popconfirm, message } from 'antd';
import React, { useRef, useState } from 'react';
import { FormattedMessage, useIntl } from '@umijs/max';
import type { FormValueType } from './components/UpdateForm';
import UpdateForm from './components/UpdateForm';
import { Col, Row } from 'antd';
import CreateForm from './components/CreateForm';
import { DatePicker, Space } from 'antd';
import { DownloadOutlined } from '@ant-design/icons';

const { RangePicker } = DatePicker;

/**
 * @en-US Add node
 * @zh-CN 添加节点
 * @param fields
 */
const handleAdd = async (fields: API.RuleListItem) => {
  const hide = message.loading('正在添加');
  try {
    await addCategory({ ...fields });
    hide();
    message.success('Added successfully');
    return true;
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
const handleUpdate = async (fields: FormValueType) => {
  const hide = message.loading('Configuring');
  try {
    await putCategoryList({
      ...fields,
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
  // console.log(selectedRows, 'selectedRows');
  // return true;
  const hide = message.loading('正在删除');
  if (!selectedRows) return true;
  const res = await deleteCategory({
    items: [selectedRows.id],
  });
  if (!res) {
    hide();
    message.error(res.message);
    return false;
  } else {
    hide();
    message.success('Deleted successfully and please refresh soon');
    return true;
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
      title: <FormattedMessage id="Category Form" defaultMessage="Category name" />,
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
    {
      title: <FormattedMessage id="pages.searchTable.customOrder" defaultMessage="customOrder" />,
      dataIndex: 'customOrder',
      valueType: 'textarea',
      search: false,
    },
    // {
    //   title: <FormattedMessage id="icon" defaultMessage="icon" />,
    //   dataIndex: 'icon',
    //   render: (dom: any, entity: any) => {
    //     // const res = getImageUrl(dom.id, dom.ext);
    //     return [
    //       <div
    //         onClick={() => {
    //           console.log(entity, 'entity');
    //         }}
    //       >
    //         <img src={entity.icon} alt="img" style={{ width: 100, height: 100 }} />
    //       </div>,
    //     ];
    //   },
    //   search: false,
    // },
    // {
    //   title: <FormattedMessage id="pages.searchTable.createdAt" defaultMessage="createdAt" />,
    //   dataIndex: 'createdAt',
    //   valueType: 'dateTime',
    //   search: false,
    // },
    // {
    //   title: <FormattedMessage id="pages.searchTable.updatedAt" defaultMessage="updatedAt" />,
    //   dataIndex: 'updatedAt',
    //   valueType: 'dateTime',
    //   search: false,
    // },
    // {
    //   title: <FormattedMessage id="pages.searchTable.titleStatus" defaultMessage="Status" />,
    //   dataIndex: 'status',
    //   hideInForm: true,
    //   valueEnum: {
    //     0: {
    //       text: (
    //         <FormattedMessage id="pages.searchTable.nameStatus.close" defaultMessage="Shut down" />
    //       ),
    //       status: 'close',
    //     },
    //     1: {
    //       text: <FormattedMessage id="pages.searchTable.nameStatus.open" defaultMessage="open" />,
    //       status: 'open',
    //     },
    //   },
    // },
    {
      title: <FormattedMessage id="pages.searchTable.titleOption" defaultMessage="Operating" />,
      dataIndex: 'option',
      valueType: 'option',
      render: (_, record) => {
        const node = renderRemoveUser('delete');
        return [
          <a
            key="config"
            onClick={() => {
              console.log(record, 'record');
              setCurrentRow(record);
              setTimeout(() => {
                handleUpdateModalVisible(true);
              }, 0);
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
  const Export = () => {
    return (
      <Col span={24} className="bg-white">
        {/* @ts-ignore */}
        <RangePicker showTime />
        <Button type="primary" className="button" icon={<DownloadOutlined />} size={'middle'}>
          Download
        </Button>
      </Col>
    );
  };
  return (
    <PageContainer>
      <Row></Row>
      <ProTable<API.RuleListItem, API.PageParams>
        actionRef={actionRef}
        rowKey="key"
        search={false}
        toolBarRender={() => [
          <Button
            type="primary"
            key="primary"
            onClick={() => {
              handleModalVisible(true);
            }}
          >
            <PlusOutlined /> <FormattedMessage id="pages.searchTable.new" defaultMessage="New" />
          </Button>,
        ]}
        request={async (params, sort, filter) => {
          params.page = params.current;
          const result = await getCategoryList({ ...params, sort, filter });
          return {
            data: result.items,
            success: true,
            total: result.meta.totalItems,
          };
        }}
        pagination={{
          pageSize: 10,
        }}
        columns={columns}
        // rowSelection={{
        //   onChange: (_, selectedRows) => {
        //     console.log('_selectedRows', _);
        //     setSelectedRows(selectedRows);
        //   },
        // }}
      />
      {selectedRowsState?.length > 0 && (
        <FooterToolbar
          extra={
            <div>
              <FormattedMessage id="pages.searchTable.chosen" defaultMessage="Chosen" />{' '}
              <a style={{ fontWeight: 600 }}>{selectedRowsState.length}</a>{' '}
              <FormattedMessage id="pages.searchTable.item" defaultMessage="项" />
              &nbsp;&nbsp;
              <span>
                <FormattedMessage
                  id="pages.searchTable.totalServiceCalls"
                  defaultMessage="Total number of service calls"
                />{' '}
                {selectedRowsState.reduce((pre, item) => pre + item.callNo!, 0)}{' '}
                <FormattedMessage id="pages.searchTable.tenThousand" defaultMessage="万" />
              </span>
            </div>
          }
        >
          <Button
            onClick={async () => {
              await handleRemove(selectedRowsState);
              setSelectedRows([]);
              actionRef.current?.reloadAndRest?.();
            }}
          >
            <FormattedMessage
              id="pages.searchTable.batchDeletion"
              defaultMessage="Batch deletion"
            />
          </Button>
        </FooterToolbar>
      )}
      {/* <ModalForm
        title={intl.formatMessage({
          id: 'pages.searchTable.createForm.newRule',
          defaultMessage: 'New rule',
        })}
        width="400px"
        open={createModalVisible}
        onVisibleChange={handleModalVisible}
        onFinish={async (value) => {
          const success = await handleAdd(value as API.RuleListItem);
          if (success) {
            handleModalVisible(false);
            if (actionRef.current) {
              actionRef.current.reload();
            }
          }
        }}
      >
        <ProFormText
          rules={[
            {
              required: true,
              message: (
                <FormattedMessage
                  id="pages.searchTable.ruleName"
                  defaultMessage="Rule name is required"
                />
              ),
            },
          ]}
          width="md"
          name="name"
        />
        <ProFormTextArea width="md" name="desc" />
      </ModalForm> */}
      <CreateForm
        updateModalVisible={createModalVisible}
        onSubmit={async (value) => {
          const success = await handleAdd(value as API.RuleListItem);
          if (success) {
            handleModalVisible(false);
            if (actionRef.current) {
              actionRef.current.reload();
            }
          }
        }}
        onCancel={() => {
          handleModalVisible(false);
          if (!showDetail) {
            setCurrentRow(undefined);
          }
        }}
      />
      {currentRow ? (
        <UpdateForm
          onSubmit={async (value) => {
            const success = await handleUpdate({ ...currentRow, ...value });
            if (success) {
              handleUpdateModalVisible(false);
              setCurrentRow(undefined);
              if (actionRef.current) {
                actionRef.current.reload();
              }
            }
          }}
          onCancel={() => {
            handleUpdateModalVisible(false);
            if (!showDetail) {
              setCurrentRow(undefined);
            }
          }}
          updateModalVisible={updateModalVisible}
          values={currentRow}
        />
      ) : null}

      <Drawer
        width={600}
        open={showDetail}
        onClose={() => {
          setCurrentRow(undefined);
          setShowDetail(false);
        }}
        closable={false}
      >
        {currentRow?.name && (
          <ProDescriptions<API.RuleListItem>
            column={2}
            title={currentRow?.name}
            request={async () => ({
              data: currentRow || {},
            })}
            params={{
              id: currentRow?.name,
            }}
            columns={columns as ProDescriptionsItemProps<API.RuleListItem>[]}
          />
        )}
      </Drawer>
    </PageContainer>
  );
};

export default TableList;
