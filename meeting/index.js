const express = require('express');
const { Eureka } = require('eureka-js-client');
const pkg = require('./package.json');

const PORT = parseInt(process.env.PORT || '8083', 10);
const HOST = process.env.HOST || 'localhost';
const EUREKA_HOST = process.env.EUREKA_HOST || 'localhost';
const EUREKA_PORT = parseInt(process.env.EUREKA_PORT || '8761', 10);
const APP_NAME = 'MEETING';

const app = express();

app.get('/api/meetings/hello', (req, res) => {
  res.send(`Hello from Meeting service (port ${PORT})`);
});

// Health endpoint declared to Eureka as healthCheckUrl
app.get('/health', (req, res) => {
  res.status(200).json({ status: 'UP' });
});

// Info endpoint declared to Eureka as statusPageUrl (name and version read from package.json)
app.get('/info', (req, res) => {
  res.json({
    app: {
      name: pkg.name,
      version: pkg.version,
      description: pkg.description,
      port: PORT,
    },
  });
});

const client = new Eureka({
  instance: {
    app: APP_NAME,
    instanceId: `${HOST}:${APP_NAME.toLowerCase()}:${PORT}`,
    hostName: HOST,
    ipAddr: '127.0.0.1',
    statusPageUrl: `http://${HOST}:${PORT}/info`,
    healthCheckUrl: `http://${HOST}:${PORT}/health`,
    homePageUrl: `http://${HOST}:${PORT}/`,
    port: { $: PORT, '@enabled': true },
    vipAddress: 'meeting',
    dataCenterInfo: {
      '@class': 'com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo',
      name: 'MyOwn',
    },
  },
  eureka: {
    host: EUREKA_HOST,
    port: EUREKA_PORT,
    servicePath: '/eureka/apps/',
    maxRetries: 10,
    requestRetryDelay: 2000,
  },
});

const server = app.listen(PORT, () => {
  console.log(`Meeting service listening on port ${PORT}`);
  client.start((err) => {
    if (err) console.error('Eureka registration failed:', err.message || err);
    else console.log(`Registered in Eureka as ${APP_NAME}`);
  });
});

// Deregister from Eureka on shutdown
const shutdown = () => {
  client.stop(() => server.close(() => process.exit(0)));
};
process.on('SIGINT', shutdown);
process.on('SIGTERM', shutdown);
