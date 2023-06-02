<!-- # Getting Started with Create React App

This project was bootstrapped with [Create React App](https://github.com/facebook/create-react-app).

## Available Scripts

In the project directory, you can run:

### `npm start`

Runs the app in the development mode.\
Open [http://localhost:3000](http://localhost:3000) to view it in your browser.

The page will reload when you make changes.\
You may also see any lint errors in the console.

### `npm test`

Launches the test runner in the interactive watch mode.\
See the section about [running tests](https://facebook.github.io/create-react-app/docs/running-tests) for more information.

### `npm run build`

Builds the app for production to the `build` folder.\
It correctly bundles React in production mode and optimizes the build for the best performance.

The build is minified and the filenames include the hashes.\
Your app is ready to be deployed!

See the section about [deployment](https://facebook.github.io/create-react-app/docs/deployment) for more information.

### `npm run eject`

**Note: this is a one-way operation. Once you `eject`, you can't go back!**

If you aren't satisfied with the build tool and configuration choices, you can `eject` at any time. This command will remove the single build dependency from your project.

Instead, it will copy all the configuration files and the transitive dependencies (webpack, Babel, ESLint, etc) right into your project so you have full control over them. All of the commands except `eject` will still work, but they will point to the copied scripts so you can tweak them. At this point you're on your own.

You don't have to ever use `eject`. The curated feature set is suitable for small and middle deployments, and you shouldn't feel obligated to use this feature. However we understand that this tool wouldn't be useful if you couldn't customize it when you are ready for it.

## Learn More

You can learn more in the [Create React App documentation](https://facebook.github.io/create-react-app/docs/getting-started).

To learn React, check out the [React documentation](https://reactjs.org/).

### Code Splitting

This section has moved here: [https://facebook.github.io/create-react-app/docs/code-splitting](https://facebook.github.io/create-react-app/docs/code-splitting)

### Analyzing the Bundle Size

This section has moved here: [https://facebook.github.io/create-react-app/docs/analyzing-the-bundle-size](https://facebook.github.io/create-react-app/docs/analyzing-the-bundle-size)

### Making a Progressive Web App

This section has moved here: [https://facebook.github.io/create-react-app/docs/making-a-progressive-web-app](https://facebook.github.io/create-react-app/docs/making-a-progressive-web-app)

### Advanced Configuration

This section has moved here: [https://facebook.github.io/create-react-app/docs/advanced-configuration](https://facebook.github.io/create-react-app/docs/advanced-configuration)

### Deployment

This section has moved here: [https://facebook.github.io/create-react-app/docs/deployment](https://facebook.github.io/create-react-app/docs/deployment)

### `npm run build` fails to minify

This section has moved here: [https://facebook.github.io/create-react-app/docs/troubleshooting#npm-run-build-fails-to-minify](https://facebook.github.io/create-react-app/docs/troubleshooting#npm-run-build-fails-to-minify) -->


<!-- PROJECT LOGO -->
<br />
<p align="center">
  <a href="https://kshrdalumni.herokuapp.com/swagger-ui/index.html">
    <img src="https://kshrdalumni.herokuapp.com/images/lqfulgatq109nudqosmegdphoto_2022-05-29_21-15-40.jpg" alt="Logo" width="180" height="180">
  </a>
</p>
<h3 align="center">JSONHub</h3>

  <p align="center">
  JSONHub comes in - an application that provides developers with high-quality fake data APIs that can be easily integrated into their projects, streamlining the development process and reducing the time and cost of       creating test data. 
    <br />
    <br />
    <a href="https://kshrdalumni.herokuapp.com/swagger-ui/index.html">View Demo</a>
  </p>

<!-- TABLE OF CONTENTS -->
<details open="open">
  <summary><h2 style="display: inline-block">Table of Contents</h2></summary>
  <ol>
    <li>
      <a href="#about-the-project">About The Project</a>
      <ul>
        <li><a href="#built-with">Built With</a></li>
      </ul>
    </li>
    <li>
      <a href="#getting-started">Getting Started</a>
      <ul>
        <li><a href="#installation">Installation</a>
    </li>
      </ul>
    </li>
    <li><a href="#usage">Usage</a></li>
<li><a href="#what-we-have-done">What we have done</a></li>
  </ol>
</details>

<!-- ABOUT THE PROJECT -->

## About The Project

### Built With

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Maven](https://maven.apache.org/)
- [Postgresql](https://www.postgresql.org/)
- [Elasticsearch](https://www.elastic.co/)

<!-- GETTING STARTED -->

## Getting Started

### Installation
### NOTE: JDK 11 required for all installation methods

## Usage

## Steps to test API

### [AuthController](http://localhost:8080/swagger-ui/index.html#/auth-controller/)
- Step 01 -> [Register](http://localhost:8080/swagger-ui/index.html#/auth-controller/register)
- Step 02 -> [Login](http://localhost:8080/swagger-ui/index.html#/auth-controller/createAuthenticationToken)
- Step 03 -> [Verify](http://localhost:8080/swagger-ui/index.html#/auth-controller/verifyOTP)

### [UserController](http://localhost:8080/swagger-ui/index.html#/user-controller/)
- Step 04 -> [get current user information](http://localhost:8080/swagger-ui/index.html#/user-controller/currentUserInfo)
- Step 05 -> [update user information](http://localhost:8080/swagger-ui/index.html#/user-controller/updateInfo)
- Step 06 -> [get all username](http://localhost:8080/swagger-ui/index.html#/user-controller/listUsername)
- Step 07 -> [update user username](http://localhost:8080/swagger-ui/index.html#/user-controller/updateUsername)

### [ProductController](http://localhost:8080/swagger-ui/index.html#/product-controller/)
- Step 08 -> [get all predefined product](http://localhost:8080/swagger-ui/index.html#/product-controller/getAllObject_1)
- Step 09 -> [get all predefined product by uuid ](http://localhost:8080/swagger-ui/index.html#/product-controller/getGoodById)

### [ProjectController](http://localhost:8080/swagger-ui/index.html#/project-controller/)
- Step 10 -> [ create new project](http://localhost:8080/swagger-ui/index.html#/project-controller/createProjects)
- Step 11 -> [ get all project of owner](http://localhost:8080/swagger-ui/index.html#/project-controller/getAllProject)
- Step 12 -> [ get all project info of owner](http://localhost:8080/swagger-ui/index.html#/project-controller/getAllInfoProject)

### [MycontrollerController](http://localhost:8080/swagger-ui/index.html#/my-controller/)
- Step 13 -> [ create controller](http://localhost:8080/swagger-ui/index.html#/my-controller/createController)
- Step 14 -> [ get controller of project](http://localhost:8080/swagger-ui/index.html#/my-controller/getController)
- Step 15 -> [ update controller](http://localhost:8080/swagger-ui/index.html#/my-controller/updateController)



## What we have done

- [AuthController](http://localhost:8083/swagger-ui/index.html#/auth-controller/)
- [UserController](http://localhost:8083/swagger-ui/index.html#/user-controller/)
- [ProductController](http://localhost:8083/swagger-ui/index.html#/product-controller)
- [ProjectController](http://localhost:8083/swagger-ui/index.html#/project-controller/)
- [MycontrollerController](http://localhost:8083/swagger-ui/index.html#/my-controller-controller/)






