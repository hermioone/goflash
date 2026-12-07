import { getDealsList, updateDealsList, addDealsList, deleteDealsList } from '@/services/api/deals';
import { PlusOutlined } from '@ant-design/icons';
import { rule } from '@/services/ant-design-pro/api';
import type { ActionType, ProColumns, ProDescriptionsItemProps } from '@ant-design/pro-components';
import {
  FooterToolbar,
  PageContainer,
  ProDescriptions,
  ProFormSelect,
  ProTable,
  TableDropdown,
} from '@ant-design/pro-components';
import { Button, Drawer, Input, message, Popconfirm } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import { FormattedMessage, useIntl } from '@umijs/max';
import type { FormValueType } from './components/UpdateForm';
import UpdateForm from './components/UpdateForm';
import CreateForm from './components/CreateForm';
import { getMedia } from '@/services/api/file';
import { DatePicker, Space, Table } from 'antd';
import * as mock from '@/mock/mock';
import io from 'socket.io-client';
import Export from '@/components/export';
import { getStoreList } from '@/services/api/store';
import { getList } from '@/services/api/brand';
import { getCategoryList } from '@/services/api/category';
import { isNil } from 'lodash';

/**
 * @en-US Add node
 * @zh-CN 添加节点
 * @param fields
 */
const handleAdd = async (fields: API.RuleListItem) => {
  const hide = message.loading('正在添加');
  try {
    const res = await addDealsList({ ...fields });
    if (!res.brand) {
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
  delete fields.pushed;
  try {
    await updateDealsList({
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
  const hide = message.loading('deleting deal item');

  // console.log(selectedRows, 'selectedRows');
  // return true;
  console.log(selectedRows, 'selectedRows');
  if (!selectedRows) return true;
  try {
    if (!selectedRows.length) {
      await deleteDealsList({
        items: [selectedRows.id],
      });
      hide();
      message.success('Deleted successfully and will refresh soon');
      return true;
    } else {
      await deleteDealsList({
        items: selectedRows.map((item) => item.id),
      });
      hide();
      message.success('Deleted successfully and will refresh soon');
      return true;
    }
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
  // const [websocket, setWebSocket] = useState(null);
  // const [wsmessage, setMessage] = useState('');
  const clientRef = useRef<any | null>(null);
  const token = localStorage.getItem('token');

  const [messageList, setMessageList] = useState<any[]>([]);
  const sendMessage = (_message) => {
    // if(clientRef.current.readyState !== 1){
    //   clientRef.current.conn
    // }
    let count = 0;
    console.log(clientRef.current, 'clientRef.current');
    message.success('push success');
    if (count === 0) {
      count++;
      clientRef.current.send(
        JSON.stringify({
          event: 'message',
          data: { id: _message.id, token: token },
        }),
      );
      clientRef.current.close();
    }
  };
  useEffect(() => {
    console.log(messageList);
  }, [messageList]);
  const initWSS = () => {
    const client = new WebSocket(`wss://${SITE_URL}/ws`);

    client.onmessage = (e) => {
      console.log(e, 'onmessage');
    };
    client.onopen = (e) => {
      console.log(e, 'open');
      client.send(
        JSON.stringify({
          event: 'online',
          data: { token: token },
        }),
      );
    };
    client.onclose = (e) => {
      // initWSS();
    };
    clientRef.current = client;
  };
  useEffect(() => {
    console.log('>>>>开始连接 socket.io');
    // const client = io('wss://goflashdeals.com/ws')
    const client = new WebSocket(`wss://${SITE_URL}/ws`);
    // client.OPEN()
    client.onmessage = (e) => {
      console.log(e, 'onmessage');
    };
    client.onopen = (e) => {
      console.log(e, 'open');
      client.send(
        JSON.stringify({
          event: 'online',
          data: { token: token },
        }),
      );
    };
    client.onclose = (e) => {
      // initWSS();
    };
    // 监听连接成功的事件
    // client.on('connect', () => {
    //   setMessageList(messageList => [
    //     ...messageList,
    //     { text: 'socket connect' }
    //   ])
    // })

    // 监听收到消息的事件
    // client.on('message', data => {
    //   console.log('>>>>收到 socket.io 消息:', data)
    // })
    clientRef.current = client;
    // 在组件销毁时关闭 socket.io 的连接
    return () => {
      clientRef.current.close();
    };
  }, []);
  useEffect(() => {
    console.log('socket change', 'clientRef.current', clientRef.current);
  }, [clientRef.current]);

  // Function to send a message to the server

  const [createModalVisible, handleModalVisible] = useState<boolean>(false);
  /**
   * @en-US The pop-up window of the distribution update window
   * @zh-CN 分布更新窗口的弹窗
   * */
  const [updateModalVisible, handleUpdateModalVisible] = useState<boolean>(false);

  const [showDetail, setShowDetail] = useState<boolean>(false);

  const actionRef = useRef<ActionType>();
  const [currentRow, setCurrentRow] = useState<API.RuleListItem>();
  const [selectedRows, setSelectedRows] = useState<API.RuleListItem[]>([]);
  async function getImageUrl(imgIdm, exp) {
    // 定义接口地址
    // const api = `http://example.com/api/image/${imgId}`;
    const res = await getMedia(imgIdm, exp);
    return res;
    // 使用 fetch 函数调用接口
  }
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

  const storeRequest = async () => {
    const stores = await getStoreList({ limit: 1000 });
    return stores.items.map((v) => ({
      label: v.name,
      value: v.id,
    }));
  };

  const brandRequest = async () => {
    const brands = await getList({ limit: 1000 });
    console.log('brands');
    console.log(brands);
    return brands.items.map((v) => ({
      label: v.name,
      value: v.id,
    }));
  };

  const categoryRequest = async () => {
    const categories = await getCategoryList({ limit: 100 });
    console.log('categories');
    console.log(categories);
    return categories.items.map((v) => ({
      label: v.name,
      value: v.id,
    }));
  };

  // Filter `option.label` match the user type `input`
  const filterStore = (input: string, option: { label: string; value: string }) => {
    console.log(input, option);
    return (option?.label ?? '').toLowerCase().includes(input.toLowerCase());
  };

  const columns: ProColumns<API.RuleListItem>[] = [
    {
      title: (
        <FormattedMessage
          id="pages.searchTable.updateForm.ruleName.Deals name"
          defaultMessage="Deals title"
        />
      ),
      search: true,
      dataIndex: 'title',
      valueType: 'textarea',
    },
    {
      title: <FormattedMessage id="pages.searchTable.sellPrice" defaultMessage="sellPrice" />,
      dataIndex: 'oldPrice',
      valueType: 'textarea',
      search: false,
      render: (dom) => {
        if (dom === 0 || dom === null || dom === '0' || dom === undefined || dom === '-') {
          return <div>-</div>;
        }
        return <span>${dom}</span>;
      },
    },
    {
      title: (
        <FormattedMessage id="pages.searchTable.discountPrice" defaultMessage="discountPrice" />
      ),
      dataIndex: 'price',
      sorter: true,
      valueType: 'textarea',
      search: false,
      render: (dom) => {
        if (dom === 0 || dom === null || dom === '0' || dom === undefined) {
          return <div>-</div>;
        }
        return <span>${dom}</span>;
      },
    },
    {
      title: <FormattedMessage id="pages.searchTable.imageUrl" defaultMessage="imageUrl" />,
      dataIndex: 'image',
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
      title: <FormattedMessage id="pages.searchTable.describe" defaultMessage="describe" />,
      dataIndex: 'description',
      valueType: 'textarea',
      search: false,
      width: 180,
      ellipsis: true,
      render: (dom) => {
        console.log('description');
        console.log(dom);
        console.log(<div dangerouslySetInnerHTML={{ __html: dom }}></div>);
        // return <div dangerouslySetInnerHTML={{__html:dom}}></div>
        return dom;
      },
    },
    {
      title: <FormattedMessage id="store" defaultMessage="store" />,
      dataIndex: 'store',
      search: true,
      valueType: 'select',
      request: storeRequest,
      render: (dom: any) => <span>{dom?.props?.text?.name}</span>,
      renderFormItem: (x, y, form) => {
        return (
          <ProFormSelect
            fieldProps={{
              onSelect: (e) => {
                const values = form.getFieldsValue();
                console.log(values, 'values');
                form.setFieldsValue({
                  ...values,
                  store: e,
                });
                actionRef.current.reload();
              },
            }}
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
            label=""
          />
        );
      },
      filters: true,
      onFilter: { filterStore },
      formItemProps: { showSearch: true },
    },
    {
      title: <FormattedMessage id="brand" defaultMessage="brand" />,
      dataIndex: 'brand',
      // valueType: 'select',
      showSearch: true,
      // request: brandRequest,
      renderFormItem: (x, y, form) => {
        return (
          <ProFormSelect
            fieldProps={{
              onSelect: (e) => {
                const values = form.getFieldsValue();
                console.log(values, 'values');
                form.setFieldsValue({
                  ...values,
                  brand: e,
                });
                form.setFieldsValue({
                  ...values,
                  brand: e,
                });
                setTimeout(() => {
                  actionRef.current.reload();
                }, 1000);
              },
            }}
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
            label=""
          />
        );
      },
      search: true,
      render: (dom: any) => <span>{dom?.props?.text?.name}</span>,
    },
    {
      title: <FormattedMessage id="category" defaultMessage="category" />,
      dataIndex: 'category',
      valueType: 'select',
      request: categoryRequest,
      search: true,
      render: (dom: any) => dom?.props?.record?.categories.map((v) => <span>{v.name}、</span>),
    },
    {
      title: <FormattedMessage id="pages.searchTable.isTop" defaultMessage="isTop" />,
      dataIndex: 'isTop',
      search: false,
      hideInForm: true,
      valueEnum: {
        false: {
          text: <FormattedMessage id="Normal" defaultMessage="Normal" />,
          status: 'Normal',
        },
        true: {
          text: <FormattedMessage id="Top" defaultMessage="Top" />,
          status: 'Top',
        },
      },
    },
    {
      title: <FormattedMessage id="pages.searchTable.isExpired" defaultMessage="isExpired" />,
      dataIndex: 'isExpired',
      search: true,
      hideInForm: true,
      valueEnum: {
        false: {
          text: <FormattedMessage id="未过期" defaultMessage="未过期" />,
          status: '未过期',
        },
        true: {
          text: <FormattedMessage id="已过期" defaultMessage="已过期" />,
          status: '已过期',
        },
      },
    },
    {
      title: <FormattedMessage id="pages.searchTable.show" defaultMessage="show" />,
      dataIndex: 'show',
      search: true,
      hideInForm: true,
      valueEnum: {
        false: {
          text: <FormattedMessage id="不展示" defaultMessage="不展示" />,
          status: '不展示',
        },
        true: {
          text: <FormattedMessage id="展示" defaultMessage="展示" />,
          status: '展示',
        },
      },
    },
    {
      title: (
        <FormattedMessage
          id="pages.searchTable.updateForm.ruleName.source"
          defaultMessage="爬虫来源"
        />
      ),
      search: true,
      dataIndex: 'source',
      valueType: 'textarea',
    },
    {
      title: <FormattedMessage id="endedAt" defaultMessage="endedAt" />,
      search: false,
      dataIndex: 'endedAt',
      valueType: 'dateTime',
      renderFormItem: (item, { defaultRender, ...rest }, form) => {
        const status = form.getFieldValue('status');
        if (`${status}` === '0') {
          return false;
        }
        if (`${status}` === '3') {
          return (
            <Input
              {...rest}
              placeholder={intl.formatMessage({
                id: 'pages.searchTable.exception',
                defaultMessage: 'Please enter the reason for the exception!',
              })}
            />
          );
        }
        return defaultRender(item);
      },
    },
    // {
    //   title: <FormattedMessage id="pages.searchTable.brand" defaultMessage="brand" />,
    //   sorter: true,
    //   search: false,
    //   dataIndex: 'brand',
    //   valueType: 'textarea',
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
      title: <FormattedMessage id="pages.searchTable.titleOption" defaultMessage="Operating" />,
      dataIndex: 'option',
      valueType: 'option',
      search: false,
      render: (_, record) => {
        const node = renderRemoveUser('delete');
        return [
          <a
            key="config"
            onClick={() => {
              setCurrentRow(record);
              handleUpdateModalVisible(true);
            }}
          >
            <FormattedMessage id="pages.searchTable.Edit" defaultMessage="edit" />
          </a>,
          <a
            key="Delete"
            onClick={() => {
              setCurrentRow(record);
            }}
          >
            {node}
          </a>,
          <a key="action">
            <TableDropdown
              onSelect={(e) => {
                if (e === 'push') {
                  sendMessage(record);
                }
              }}
              key="actionGroup"
              menus={[
                {
                  key: 'push',
                  name: 'Push',
                },
                // { key: 'top', name: 'Set Top' },
              ]}
            />
            ,
          </a>,
        ];
      },
    },
  ];

  return (
    <PageContainer>
      <ProTable<API.RuleListItem, API.PageParams>
        search={{ filterType: 'query' }}
        actionRef={actionRef}
        headerTitle={intl.formatMessage({
          id: 'Deals List',
          defaultMessage: 'Deals List',
        })}
        rowKey="id"
        // search={{
        //   labelWidth: 120,
        // }}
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
          console.log(params, sort, filter);
          params.page = params.current;
          params.limit = params.pageSize;
          if (!isNil(params.title) && params.title !== '') {
            params.search = params.title;
          }
          const result = await getDealsList({ ...params, sort, filter });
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
        rowSelection={{
          // selections: [Table.SELECTION_ALL, Table.SELECTION_INVERT],
          // defaultSelectedRowKeys: [1],
          onChange: (_, selectedRows) => {
            setSelectedRows(selectedRows);
          },
        }}
      />
      {selectedRows?.length > 0 && (
        <FooterToolbar
          extra={
            <div>
              <FormattedMessage id="pages.searchTable.chosen" defaultMessage="Chosen" />{' '}
              <a style={{ fontWeight: 600 }}>{selectedRows.length}</a>{' '}
              <FormattedMessage id="pages.searchTable.item" defaultMessage="项" />
            </div>
          }
        >
          <Button
            onClick={async () => {
              await handleRemove(selectedRows);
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
      {/* <div>{wsmessage}</div> */}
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
      <UpdateForm
        onSubmit={async (value) => {
          console.log(value, 'value');
          // ...currentRow,
          const success = await handleUpdate({ id: currentRow?.id, ...value });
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
        values={currentRow || {}}
      />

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
